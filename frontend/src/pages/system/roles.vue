<script setup lang="ts">
import {
  ChevronDownIcon,
  ChevronRightIcon,
  ChevronsDownUpIcon,
  ChevronsUpDownIcon,
  FolderIcon,
  KeyRoundIcon,
  PlusIcon,
  RefreshCwIcon,
  SearchIcon,
  ShieldCheckIcon,
  Trash2Icon,
} from '@lucide/vue'
import { computed, onMounted, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { toast } from 'vue-sonner'

import type { SelectionItem, SysResource, SysRole } from '@/services/api/system.api'

import ConfirmDialog from '@/components/confirm-dialog.vue'
import { BasicPage } from '@/components/global-layout'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import { Checkbox } from '@/components/ui/checkbox'
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog'
import { Input } from '@/components/ui/input'
import { Label } from '@/components/ui/label'
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table'
import { usePermission } from '@/composables/use-permission'
import { iconComponent } from '@/constants/icon-options'
import {
  assignRoleResources,
  createRole,
  deleteRole,
  fetchResources,
  fetchRoleResourceOptions,
  fetchRoles,
  updateRole,
} from '@/services/api/system.api'

const { t } = useI18n()
const { hasPermission } = usePermission()

const canCreate = computed(() => hasPermission('role:add'))
const canEdit = computed(() => hasPermission('role:edit'))
const canDelete = computed(() => hasPermission('role:delete'))
const canAssignResources = computed(() => hasPermission('role:allotResource'))
const hasRowActions = computed(() => canEdit.value || canDelete.value || canAssignResources.value)

const loading = ref(false)
const rows = ref<SysRole[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const keyword = ref('')

const formOpen = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({ name: '', description: '', available: 1 })

interface RawResourceNode extends SelectionItem {
  children: RawResourceNode[]
}

interface ResourceTreeNode extends RawResourceNode {
  depth: number
  hasChildren: boolean
  checked: boolean
  indeterminate: boolean
}

const resourceDialogOpen = ref(false)
const resourceTarget = ref<SysRole | null>(null)
const resourceOptions = ref<SelectionItem[]>([])
const resourceKeyword = ref('')
const checkedIds = ref<Set<number>>(new Set())
const expandedIds = ref<Set<number>>(new Set())

const deleteOpen = ref(false)
const deleteTarget = ref<SysRole | null>(null)

function askDelete(row: SysRole) {
  deleteTarget.value = row
  deleteOpen.value = true
}

async function load() {
  loading.value = true
  try {
    const res = await fetchRoles({ page: page.value, pageSize, keyword: keyword.value })
    rows.value = res.data.list
    total.value = res.data.total
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.roles.loadFailed'))
  }
  finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', description: '', available: 1 })
  formOpen.value = true
}

function openEdit(row: SysRole) {
  editingId.value = row.id
  Object.assign(form, { name: row.name, description: row.description || '', available: row.available })
  formOpen.value = true
}

async function submitForm() {
  try {
    if (editingId.value === null)
      await createRole({ ...form })
    else
      await updateRole(editingId.value, { ...form })
    toast.success(t('system.roles.saved'))
    formOpen.value = false
    await load()
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.common.saveFailed'))
  }
}

async function remove() {
  if (!deleteTarget.value)
    return
  try {
    await deleteRole(deleteTarget.value.id)
    toast.success(t('system.roles.deleted'))
    await load()
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.common.deleteFailed'))
  }
  finally {
    deleteTarget.value = null
  }
}

function buildRawTree(items: SelectionItem[]): RawResourceNode[] {
  const sorted = [...items].sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0) || a.id - b.id)
  const nodes = new Map<number, RawResourceNode>()
  for (const item of sorted) {
    nodes.set(item.id, { ...item, children: [] })
  }
  const roots: RawResourceNode[] = []
  for (const node of nodes.values()) {
    const parent = node.parentId ? nodes.get(node.parentId) : undefined
    if (parent && parent !== node) {
      parent.children.push(node)
    }
    else {
      roots.push(node)
    }
  }
  return roots
}

function collectSubtreeIds(node: RawResourceNode): number[] {
  return [node.id, ...node.children.flatMap(collectSubtreeIds)]
}

function flattenTree(
  nodes: RawResourceNode[],
  selected: Set<number>,
  opened: Set<number>,
  depth = 0,
): ResourceTreeNode[] {
  const rows: ResourceTreeNode[] = []
  for (const node of nodes) {
    const subtree = collectSubtreeIds(node)
    const allSelected = subtree.every(id => selected.has(id))
    const someSelected = subtree.some(id => selected.has(id))
    const hasChildren = node.children.length > 0
    rows.push({
      ...node,
      depth,
      hasChildren,
      checked: allSelected,
      indeterminate: !allSelected && someSelected,
    })
    if (hasChildren && opened.has(node.id)) {
      rows.push(...flattenTree(node.children, selected, opened, depth + 1))
    }
  }
  return rows
}

const filteredResources = computed(() => {
  const kw = resourceKeyword.value.trim().toLowerCase()
  const items = resourceOptions.value
  if (!kw) {
    return items
  }
  const matched = items.filter(item => (item.name || '').toLowerCase().includes(kw))
  const byId = new Map(items.map(item => [item.id, item]))
  const kept = new Set<number>(matched.map(item => item.id))
  for (const id of [...kept]) {
    let current = byId.get(id)
    const seen = new Set<number>()
    while (current?.parentId && !seen.has(current.parentId)) {
      seen.add(current.parentId)
      kept.add(current.parentId)
      current = byId.get(current.parentId)
    }
  }
  return items.filter(item => kept.has(item.id))
})

const effectiveExpanded = computed(() =>
  resourceKeyword.value.trim()
    ? new Set(filteredResources.value.map(item => item.id))
    : expandedIds.value,
)

const resourceTreeRows = computed(() =>
  flattenTree(buildRawTree(filteredResources.value), checkedIds.value, effectiveExpanded.value),
)

function ancestorIds(id: number): number[] {
  const byId = new Map(resourceOptions.value.map(item => [item.id, item]))
  const result: number[] = []
  let current = byId.get(id)
  const seen = new Set<number>([id])
  while (current?.parentId && !seen.has(current.parentId)) {
    seen.add(current.parentId)
    result.push(current.parentId)
    current = byId.get(current.parentId)
  }
  return result
}

function setResourceChecked(node: ResourceTreeNode, value: boolean) {
  const next = new Set(checkedIds.value)
  const subtree = collectSubtreeIds(node)
  if (value) {
    for (const id of subtree) {
      next.add(id)
    }
    for (const id of ancestorIds(node.id)) {
      next.add(id)
    }
  }
  else {
    for (const id of subtree) {
      next.delete(id)
    }
  }
  checkedIds.value = next
}

function toggleExpand(id: number) {
  const next = new Set(expandedIds.value)
  if (next.has(id)) {
    next.delete(id)
  }
  else {
    next.add(id)
  }
  expandedIds.value = next
}

function expandAllResources() {
  expandedIds.value = new Set(resourceOptions.value.map(item => item.id))
}

function collapseAllResources() {
  expandedIds.value = new Set()
}

function nodeIconComponent(node: ResourceTreeNode) {
  return iconComponent(node.icon || '') || (node.type === 'button' ? KeyRoundIcon : FolderIcon)
}

async function fetchResourceMeta(): Promise<Map<number, SysResource>> {
  const meta = new Map<number, SysResource>()
  const pageSize = 200
  let page = 1
  while (true) {
    const res = await fetchResources({ page, pageSize })
    for (const item of res.data.list) {
      meta.set(item.id, item)
    }
    if (res.data.list.length === 0 || page * pageSize >= res.data.total) {
      break
    }
    page++
  }
  return meta
}

async function openResources(row: SysRole) {
  resourceTarget.value = row
  try {
    const res = await fetchRoleResourceOptions(row.id)
    const options = res.data
    // Fallback for backend builds that do not include tree metadata in resource-options yet.
    if (options.some(item => item.parentId == null)) {
      const meta = await fetchResourceMeta()
      for (const item of options) {
        const info = meta.get(item.id)
        if (info) {
          item.parentId = info.parentId
          item.type = info.type
          item.icon = info.icon
          item.sort = info.sort
        }
      }
    }
    resourceOptions.value = options
    checkedIds.value = new Set(options.filter(item => item.checked).map(item => item.id))
    expandedIds.value = new Set(options.map(item => item.id))
    resourceKeyword.value = ''
    resourceDialogOpen.value = true
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.roles.loadResourcesFailed'))
  }
}

async function saveResources() {
  if (!resourceTarget.value)
    return
  try {
    await assignRoleResources(resourceTarget.value.id, Array.from(checkedIds.value))
    toast.success(t('system.roles.assignSaved'))
    resourceDialogOpen.value = false
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.roles.assignFailed'))
  }
}

onMounted(load)
</script>

<template>
  <BasicPage :title="t('system.roles.title')" :description="t('system.roles.description')" sticky>
    <template #actions>
      <Button variant="outline" @click="load">
        <RefreshCwIcon />
        {{ t('system.common.refresh') }}
      </Button>
      <Button v-if="canCreate" @click="openCreate">
        <PlusIcon />
        {{ t('system.roles.create') }}
      </Button>
    </template>

    <div class="flex items-center gap-2 mb-4">
      <div class="relative w-64">
        <SearchIcon class="absolute left-2.5 top-2.5 size-4 text-muted-foreground" />
        <Input v-model="keyword" class="pl-8" :placeholder="t('system.roles.searchPlaceholder')" @keyup.enter="load" />
      </div>
      <Button variant="secondary" @click="load">
        {{ t('system.common.search') }}
      </Button>
    </div>

    <div class="rounded-md border">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead>ID</TableHead>
            <TableHead>{{ t('system.roles.name') }}</TableHead>
            <TableHead>{{ t('system.roles.descriptionLabel') }}</TableHead>
            <TableHead>{{ t('system.roles.status') }}</TableHead>
            <TableHead>{{ t('system.roles.createdAt') }}</TableHead>
            <TableHead v-if="hasRowActions" class="text-right">
              {{ t('system.common.actions') }}
            </TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          <TableRow v-for="row in rows" :key="row.id">
            <TableCell>{{ row.id }}</TableCell>
            <TableCell class="font-medium">
              {{ row.name }}
            </TableCell>
            <TableCell>{{ row.description }}</TableCell>
            <TableCell>
              <Badge :variant="row.available === 1 ? 'default' : 'destructive'">
                {{ row.available === 1 ? t('system.common.enabled') : t('system.common.disabled') }}
              </Badge>
            </TableCell>
            <TableCell>{{ row.createTime }}</TableCell>
            <TableCell v-if="hasRowActions" class="text-right">
              <div class="flex items-center justify-end gap-1">
                <Button v-if="canAssignResources" variant="ghost" size="sm" @click="openResources(row)">
                  <ShieldCheckIcon />
                  {{ t('system.roles.resources') }}
                </Button>
                <Button v-if="canEdit" variant="ghost" size="sm" @click="openEdit(row)">
                  {{ t('system.common.edit') }}
                </Button>
                <Button v-if="canDelete" variant="ghost" size="sm" @click="askDelete(row)">
                  <Trash2Icon />
                </Button>
              </div>
            </TableCell>
          </TableRow>
          <TableRow v-if="!loading && rows.length === 0">
            <TableCell :colspan="hasRowActions ? 6 : 5" class="text-center text-muted-foreground py-8">
              {{ t('system.roles.empty') }}
            </TableCell>
          </TableRow>
        </TableBody>
      </Table>
    </div>

    <div class="flex items-center justify-between mt-4 text-sm text-muted-foreground">
      <span>{{ t('system.common.total', { count: total }) }}</span>
      <div class="flex items-center gap-2">
        <Button variant="outline" size="sm" :disabled="page <= 1" @click="page--; load()">
          {{ t('system.common.previous') }}
        </Button>
        <span>{{ t('system.common.page', { page }) }}</span>
        <Button variant="outline" size="sm" :disabled="page * pageSize >= total" @click="page++; load()">
          {{ t('system.common.next') }}
        </Button>
      </div>
    </div>

    <Dialog v-model:open="formOpen">
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{{ editingId === null ? t('system.roles.create') : t('system.roles.edit') }}</DialogTitle>
          <DialogDescription>{{ t('system.roles.formDescription') }}</DialogDescription>
        </DialogHeader>
        <div class="grid gap-3 py-2">
          <div class="grid gap-1.5">
            <Label for="role-name">{{ t('system.roles.name') }}</Label>
            <Input id="role-name" v-model="form.name" />
          </div>
          <div class="grid gap-1.5">
            <Label for="role-description">{{ t('system.roles.descriptionLabel') }}</Label>
            <Input id="role-description" v-model="form.description" />
          </div>
        </div>
        <DialogFooter>
          <Button variant="outline" @click="formOpen = false">
            {{ t('system.common.cancel') }}
          </Button>
          <Button @click="submitForm">
            {{ t('system.common.save') }}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>

    <ConfirmDialog v-model:open="deleteOpen" destructive @confirm="remove">
      <template #title>
        {{ t('system.roles.delete') }}
      </template>
      <template #description>
        {{ t('system.common.deleteConfirm', { label: t('system.roles.delete'), name: deleteTarget?.name }) }}
      </template>
    </ConfirmDialog>

    <Dialog v-model:open="resourceDialogOpen">
      <DialogContent class="max-h-[85vh] gap-4">
        <DialogHeader>
          <DialogTitle>{{ t('system.roles.assignTitle', { name: resourceTarget?.name }) }}</DialogTitle>
          <DialogDescription>{{ t('system.roles.assignDescription') }}</DialogDescription>
        </DialogHeader>
        <div class="flex items-center gap-2 py-2">
          <div class="relative flex-1">
            <SearchIcon class="absolute left-2.5 top-2.5 size-4 text-muted-foreground" />
            <Input v-model="resourceKeyword" class="pl-8" :placeholder="t('system.roles.searchResource')" />
          </div>
          <Button variant="outline" size="sm" @click="expandAllResources">
            <ChevronsUpDownIcon />
            {{ t('system.common.expandAll') }}
          </Button>
          <Button variant="outline" size="sm" @click="collapseAllResources">
            <ChevronsDownUpIcon />
            {{ t('system.common.collapseAll') }}
          </Button>
        </div>
        <div class="max-h-[52vh] overflow-y-auto rounded-md border">
          <div
            v-for="node in resourceTreeRows"
            :key="node.id"
            class="flex items-center gap-2 py-1.5 pr-3 text-sm hover:bg-muted/50"
            :style="{ paddingLeft: `${node.depth * 20 + 8}px` }"
          >
            <button
              type="button"
              class="flex size-5 shrink-0 items-center justify-center rounded-sm text-muted-foreground hover:text-foreground"
              :class="node.hasChildren ? '' : 'invisible'"
              :aria-label="effectiveExpanded.has(node.id) ? t('system.common.collapse') : t('system.common.expand')"
              @click="toggleExpand(node.id)"
            >
              <ChevronDownIcon v-if="effectiveExpanded.has(node.id)" class="size-4" />
              <ChevronRightIcon v-else class="size-4" />
            </button>
            <Checkbox
              :model-value="node.checked ? true : node.indeterminate ? 'indeterminate' : false"
              @update:model-value="setResourceChecked(node, $event === true)"
            />
            <component :is="nodeIconComponent(node)" class="size-4 shrink-0 text-muted-foreground" />
            <label class="flex-1 cursor-pointer select-none truncate" @click="setResourceChecked(node, !node.checked)">
              {{ node.name }}
            </label>
            <Badge
              variant="outline"
              class="text-[11px] font-normal"
              :class="node.type === 'button'
                ? 'border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-800/60 dark:bg-amber-950/40 dark:text-amber-300'
                : 'border-blue-200 bg-blue-50 text-blue-700 dark:border-blue-800/60 dark:bg-blue-950/40 dark:text-blue-300'"
            >
              {{ node.type === 'button' ? t('system.common.button') : t('system.common.menu') }}
            </Badge>
          </div>
          <div v-if="resourceTreeRows.length === 0" class="py-8 text-center text-sm text-muted-foreground">
            {{ t('system.roles.noMatchResources') }}
          </div>
        </div>
        <div class="flex items-center justify-between text-xs text-muted-foreground">
          <span>{{ t('system.roles.selectedCount', { selected: checkedIds.size, total: resourceOptions.length }) }}</span>
          <span>{{ t('system.roles.parentHint') }}</span>
        </div>
        <DialogFooter>
          <Button variant="outline" @click="resourceDialogOpen = false">
            {{ t('system.common.cancel') }}
          </Button>
          <Button @click="saveResources">
            {{ t('system.common.save') }}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  </BasicPage>
</template>

<route lang="yaml">
meta:
  auth: true
</route>
