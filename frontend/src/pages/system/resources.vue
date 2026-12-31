<script setup lang="ts">
import {
  ChevronDownIcon,
  ChevronLeftIcon,
  ChevronRightIcon,
  ChevronsDownUpIcon,
  ChevronsUpDownIcon,
  CircleOffIcon,
  FolderIcon,
  KeyRoundIcon,
  PlusIcon,
  RefreshCwIcon,
  SearchIcon,
  Trash2Icon,
} from '@lucide/vue'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import { toast } from 'vue-sonner'

import type { SysResource } from '@/services/api/system.api'

import ConfirmDialog from '@/components/confirm-dialog.vue'
import { BasicPage } from '@/components/global-layout'
import { Badge } from '@/components/ui/badge'
import { Button } from '@/components/ui/button'
import {
  Combobox,
  ComboboxAnchor,
  ComboboxEmpty,
  ComboboxInput,
  ComboboxItem,
  ComboboxList,
  ComboboxTrigger,
  ComboboxViewport,
} from '@/components/ui/combobox'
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
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select'
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table'
import { usePermission } from '@/composables/use-permission'
import { iconComponent, iconOptions } from '@/constants/icon-options'
import { createResource, deleteResource, fetchResources, updateResource } from '@/services/api/system.api'

const { t } = useI18n()
const { hasPermission } = usePermission()

const canCreate = computed(() => hasPermission('resource:add'))
const canEdit = computed(() => hasPermission('resource:edit'))
const canDelete = computed(() => hasPermission('resource:delete'))
const hasRowActions = computed(() => canEdit.value || canDelete.value)

interface ResourceTreeNode extends SysResource {
  children: ResourceTreeNode[]
}

interface FlatRow extends ResourceTreeNode {
  depth: number
  hasChildren: boolean
}

interface ParentOption {
  value: string
  label: string
  name: string
}

const typeBadgeClasses: Record<string, string> = {
  menu: 'border-blue-200 bg-blue-50 text-blue-700 dark:border-blue-800/60 dark:bg-blue-950/40 dark:text-blue-300',
  button: 'border-amber-200 bg-amber-50 text-amber-700 dark:border-amber-800/60 dark:bg-amber-950/40 dark:text-amber-300',
}

function typeBadgeClass(type: string) {
  return typeBadgeClasses[type] || 'border-muted bg-muted/50 text-muted-foreground'
}

const loading = ref(false)
const allRows = ref<SysResource[]>([])
const keyword = ref('')
const typeFilter = ref('all')
const expanded = ref<Set<number>>(new Set())

const deleteOpen = ref(false)
const deleteTarget = ref<SysResource | null>(null)

function askDelete(row: SysResource) {
  deleteTarget.value = row
  deleteOpen.value = true
}

const formOpen = ref(false)
const editingId = ref<number | null>(null)
const parentValue = ref('0')
const parentPickerOpen = ref(false)
const parentQuery = ref('')
watch(parentPickerOpen, (open) => {
  if (!open)
    parentQuery.value = ''
})
const form = reactive({
  name: '',
  type: 'menu',
  url: '',
  permission: '',
  route: '',
  parentId: 0,
  sort: 0,
  icon: '',
  available: 1,
})

function buildTree(items: SysResource[]): ResourceTreeNode[] {
  const sorted = [...items].sort((a, b) => (a.sort ?? 0) - (b.sort ?? 0) || a.id - b.id)
  const nodes = new Map<number, ResourceTreeNode>()
  for (const item of sorted) {
    nodes.set(item.id, { ...item, children: [] })
  }
  const roots: ResourceTreeNode[] = []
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

function flatten(nodes: ResourceTreeNode[], opened: Set<number>, depth = 0): FlatRow[] {
  const result: FlatRow[] = []
  for (const node of nodes) {
    const hasChildren = node.children.length > 0
    result.push({ ...node, depth, hasChildren })
    if (hasChildren && opened.has(node.id)) {
      result.push(...flatten(node.children, opened, depth + 1))
    }
  }
  return result
}

function includesAncestors(items: SysResource[], matched: Set<number>): SysResource[] {
  const byId = new Map(items.map(item => [item.id, item]))
  const kept = new Set<number>(matched)
  for (const id of matched) {
    let current = byId.get(id)
    const seen = new Set<number>()
    while (current?.parentId && !seen.has(current.parentId)) {
      seen.add(current.parentId)
      kept.add(current.parentId)
      current = byId.get(current.parentId)
    }
  }
  return items.filter(item => kept.has(item.id))
}

const filteredRows = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  const type = typeFilter.value === 'all' ? '' : typeFilter.value
  if (!kw && !type) {
    return allRows.value
  }
  const matched = allRows.value.filter((row) => {
    const typeOk = !type || row.type === type
    const kwOk = !kw || [row.name, row.permission, row.url, row.route]
      .some(value => (value || '').toLowerCase().includes(kw))
    return typeOk && kwOk
  })
  return includesAncestors(allRows.value, new Set(matched.map(row => row.id)))
})

const tree = computed(() => buildTree(filteredRows.value))
const visibleRows = computed(() => flatten(tree.value, expanded.value))
const total = computed(() => allRows.value.length)

const allTree = computed(() => buildTree(allRows.value))
const allOpened = computed(() => new Set(allRows.value.map(row => row.id)))

function descendantIds(rootId: number): Set<number> {
  const result = new Set<number>([rootId])
  let changed = true
  while (changed) {
    changed = false
    for (const row of allRows.value) {
      if (row.parentId && result.has(row.parentId) && !result.has(row.id)) {
        result.add(row.id)
        changed = true
      }
    }
  }
  return result
}

const parentOptions = computed<ParentOption[]>(() => {
  const excluded = editingId.value === null ? new Set<number>() : descendantIds(editingId.value)
  return flatten(allTree.value, allOpened.value)
    .filter(node => !excluded.has(node.id))
    .map(node => ({
      value: String(node.id),
      label: `${'　'.repeat(node.depth)}${node.depth > 0 ? '└ ' : ''}${node.name}`,
      name: node.name,
    }))
})

const parentLabel = computed(() => {
  if (parentValue.value === '0') {
    return t('system.common.rootNode')
  }
  return parentOptions.value.find(option => option.value === parentValue.value)?.name || t('system.common.selectParent')
})

const ICON_PAGE_SIZE = 25 // 5 rows x 5 columns

const iconPickerOpen = ref(false)
const iconSelection = ref('__none__')
const iconQuery = ref('')
const iconPage = ref(1)
const filteredIconOptions = computed(() => {
  const q = iconQuery.value.trim().toLowerCase()
  if (!q) {
    return iconOptions
  }
  return iconOptions.filter(option =>
    option.value.toLowerCase().includes(q) || option.label.toLowerCase().includes(q),
  )
})
const iconGridOptions = computed(() => {
  if (iconQuery.value.trim()) {
    return filteredIconOptions.value
  }
  return [{ value: '__none__', label: t('system.common.noIcon'), component: CircleOffIcon }, ...filteredIconOptions.value]
})
const iconPageCount = computed(() => Math.max(1, Math.ceil(iconGridOptions.value.length / ICON_PAGE_SIZE)))
const pagedIconOptions = computed(() => iconGridOptions.value.slice(
  (iconPage.value - 1) * ICON_PAGE_SIZE,
  iconPage.value * ICON_PAGE_SIZE,
))
const selectedIconComponent = computed(() => iconComponent(
  iconSelection.value === '__none__' ? '' : iconSelection.value,
))

watch(iconPickerOpen, (open) => {
  if (open) {
    iconQuery.value = ''
    iconPage.value = 1
  }
})
watch(iconQuery, () => {
  iconPage.value = 1
})
watch(iconPageCount, (count) => {
  if (iconPage.value > count) {
    iconPage.value = count
  }
})

function selectIcon(value: string) {
  iconSelection.value = value
  iconPickerOpen.value = false
}

function rowIconComponent(row: SysResource) {
  return iconComponent(row.icon) || (row.type === 'button' ? KeyRoundIcon : FolderIcon)
}

function toggle(row: FlatRow) {
  if (!row.hasChildren) {
    return
  }
  const next = new Set(expanded.value)
  if (next.has(row.id)) {
    next.delete(row.id)
  }
  else {
    next.add(row.id)
  }
  expanded.value = next
}

function expandAll() {
  expanded.value = new Set(filteredRows.value.map(row => row.id))
}

function collapseAll() {
  expanded.value = new Set()
}

async function load() {
  loading.value = true
  try {
    const first = await fetchResources({ page: 1, pageSize: 200 })
    const rows = [...first.data.list]
    const pages = Math.ceil(first.data.total / 200)
    for (let p = 2; p <= pages; p++) {
      const res = await fetchResources({ page: p, pageSize: 200 })
      rows.push(...res.data.list)
    }
    allRows.value = rows
    expandAll()
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.resources.loadFailed'))
  }
  finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, { name: '', type: 'menu', url: '', permission: '', route: '', parentId: 0, sort: 0, icon: '', available: 1 })
  parentValue.value = '0'
  iconSelection.value = '__none__'
  iconQuery.value = ''
  iconPage.value = 1
  iconPickerOpen.value = false
  formOpen.value = true
}

function openEdit(row: SysResource) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    type: row.type,
    url: row.url || '',
    permission: row.permission || '',
    route: row.route || '',
    parentId: row.parentId,
    sort: row.sort,
    icon: row.icon || '',
    available: row.available,
  })
  parentValue.value = String(row.parentId ?? 0)
  iconSelection.value = row.icon || '__none__'
  iconQuery.value = ''
  iconPage.value = 1
  iconPickerOpen.value = false
  formOpen.value = true
}

async function submitForm() {
  try {
    const body = {
      ...form,
      parentId: Number(parentValue.value || 0),
      icon: iconSelection.value === '__none__' ? '' : iconSelection.value,
    }
    if (editingId.value === null) {
      await createResource(body)
    }
    else {
      await updateResource(editingId.value, body)
    }
    toast.success(t('system.resources.saved'))
    formOpen.value = false
    await load()
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.common.saveFailed'))
  }
}

async function remove() {
  if (!deleteTarget.value) {
    return
  }
  try {
    await deleteResource(deleteTarget.value.id)
    toast.success(t('system.resources.deleted'))
    await load()
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.common.deleteFailed'))
  }
  finally {
    deleteTarget.value = null
  }
}

onMounted(load)
</script>

<template>
  <BasicPage>
    <div class="flex items-center gap-2 mb-4">
      <div class="relative w-64">
        <SearchIcon class="absolute left-2.5 top-2.5 size-4 text-muted-foreground" />
        <Input v-model="keyword" class="pl-8" :placeholder="t('system.resources.searchPlaceholder')" @keyup.enter="load" />
      </div>
      <Select v-model="typeFilter">
        <SelectTrigger class="w-36">
          <SelectValue :placeholder="t('system.resources.allTypes')" />
        </SelectTrigger>
        <SelectContent>
          <SelectItem value="all">
            {{ t('system.resources.allTypes') }}
          </SelectItem>
          <SelectItem value="menu">
            menu
          </SelectItem>
          <SelectItem value="button">
            button
          </SelectItem>
        </SelectContent>
      </Select>
      <Button variant="secondary" @click="load">
        {{ t('system.common.search') }}
      </Button>
      <div class="flex-1" />
      <Button variant="ghost" size="sm" @click="expandAll">
        <ChevronsUpDownIcon />
        {{ t('system.common.expandAll') }}
      </Button>
      <Button variant="ghost" size="sm" @click="collapseAll">
        <ChevronsDownUpIcon />
        {{ t('system.common.collapseAll') }}
      </Button>
      <Button v-if="canCreate" @click="openCreate">
        <PlusIcon />
        {{ t('system.resources.create') }}
      </Button>
      <Button
        variant="outline"
        size="icon"
        :title="t('system.common.refresh')"
        :aria-label="t('system.common.refresh')"
        @click="load"
      >
        <RefreshCwIcon />
      </Button>
    </div>

    <div class="rounded-md border">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead>ID</TableHead>
            <TableHead>{{ t('system.resources.name') }}</TableHead>
            <TableHead>{{ t('system.resources.type') }}</TableHead>
            <TableHead>{{ t('system.resources.permission') }}</TableHead>
            <TableHead>{{ t('system.resources.url') }}</TableHead>
            <TableHead>{{ t('system.resources.route') }}</TableHead>
            <TableHead>{{ t('system.resources.sort') }}</TableHead>
            <TableHead v-if="hasRowActions" class="text-right">
              {{ t('system.common.actions') }}
            </TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          <TableRow v-for="row in visibleRows" :key="row.id">
            <TableCell>{{ row.id }}</TableCell>
            <TableCell class="font-medium whitespace-nowrap">
              <div class="flex items-center" :style="{ paddingLeft: `${row.depth * 20}px` }">
                <Button
                  v-if="row.hasChildren"
                  variant="ghost"
                  size="icon"
                  class="size-6 mr-1"
                  @click="toggle(row)"
                >
                  <ChevronDownIcon v-if="expanded.has(row.id)" class="size-4" />
                  <ChevronRightIcon v-else class="size-4" />
                </Button>
                <span v-else class="inline-block size-6 mr-1" />
                <component :is="rowIconComponent(row)" class="size-4 shrink-0 text-muted-foreground" />
                <span class="ml-1.5">{{ row.name }}</span>
              </div>
            </TableCell>
            <TableCell>
              <Badge variant="outline" :class="typeBadgeClass(row.type)">
                {{ row.type }}
              </Badge>
            </TableCell>
            <TableCell>{{ row.permission || '-' }}</TableCell>
            <TableCell>{{ row.url || '-' }}</TableCell>
            <TableCell>{{ row.route || '-' }}</TableCell>
            <TableCell>{{ row.sort }}</TableCell>
            <TableCell v-if="hasRowActions" class="text-right">
              <div class="flex items-center justify-end gap-1">
                <Button v-if="canEdit" variant="ghost" size="sm" @click="openEdit(row)">
                  {{ t('system.common.edit') }}
                </Button>
                <Button v-if="canDelete" variant="ghost" size="sm" @click="askDelete(row)">
                  <Trash2Icon />
                </Button>
              </div>
            </TableCell>
          </TableRow>
          <TableRow v-if="!loading && visibleRows.length === 0">
            <TableCell :colspan="hasRowActions ? 8 : 7" class="text-center text-muted-foreground py-8">
              {{ t('system.resources.empty') }}
            </TableCell>
          </TableRow>
        </TableBody>
      </Table>
    </div>

    <div class="flex items-center justify-between mt-4 text-sm text-muted-foreground">
      <span>{{ t('system.common.total', { count: total }) }}</span>
      <span>{{ t('system.resources.expandedCount', { visible: visibleRows.length, total: filteredRows.length }) }}</span>
    </div>

    <ConfirmDialog v-model:open="deleteOpen" destructive @confirm="remove">
      <template #title>
        {{ t('system.resources.delete') }}
      </template>
      <template #description>
        {{ t('system.common.deleteConfirm', { label: t('system.resources.delete'), name: deleteTarget?.name }) }}
      </template>
    </ConfirmDialog>

    <Dialog v-model:open="formOpen">
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{{ editingId === null ? t('system.resources.create') : t('system.resources.edit') }}</DialogTitle>
          <DialogDescription>{{ t('system.resources.formDescription') }}</DialogDescription>
        </DialogHeader>
        <div class="grid grid-cols-2 gap-3 py-2">
          <div class="grid gap-1.5">
            <Label for="res-name">{{ t('system.resources.name') }}</Label>
            <Input id="res-name" v-model="form.name" />
          </div>
          <div class="grid gap-1.5">
            <Label for="res-type">{{ t('system.resources.type') }}</Label>
            <Select v-model="form.type">
              <SelectTrigger id="res-type" class="w-full">
                <SelectValue :placeholder="t('system.resources.selectType')" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="menu">
                  menu
                </SelectItem>
                <SelectItem value="button">
                  button
                </SelectItem>
              </SelectContent>
            </Select>
          </div>
          <div class="grid gap-1.5">
            <Label for="res-permission">{{ t('system.resources.permission') }}</Label>
            <Input id="res-permission" v-model="form.permission" />
          </div>
          <div class="grid gap-1.5">
            <Label for="res-url">{{ t('system.resources.url') }}</Label>
            <Input id="res-url" v-model="form.url" />
          </div>
          <div class="grid gap-1.5">
            <Label for="res-route">{{ t('system.resources.route') }}</Label>
            <Input id="res-route" v-model="form.route" />
          </div>
          <div class="grid gap-1.5">
            <Label for="res-parent">{{ t('system.resources.parent') }}</Label>
            <Combobox v-model="parentValue" v-model:open="parentPickerOpen">
              <ComboboxAnchor class="w-full">
                <ComboboxTrigger
                  id="res-parent"
                  class="flex h-9 w-full items-center justify-between gap-2 rounded-md border border-input bg-transparent px-3 py-2 text-sm shadow-xs outline-none transition-[color,box-shadow] focus-visible:border-ring focus-visible:ring-[3px] focus-visible:ring-ring/50 [&_svg]:shrink-0"
                >
                  <span class="truncate">{{ parentLabel }}</span>
                  <ChevronDownIcon class="ml-auto size-4 opacity-50" />
                </ComboboxTrigger>
              </ComboboxAnchor>
              <ComboboxList class="w-[var(--reka-combobox-trigger-width)] max-w-[320px] p-0">
                <ComboboxInput
                  v-model="parentQuery"
                  :display-value="() => ''"
                  :placeholder="t('system.resources.parentSearch')"
                />
                <ComboboxViewport class="max-h-60 overflow-y-auto p-1">
                  <ComboboxItem value="0" :text-value="t('system.common.rootNode')">
                    {{ t('system.common.rootNode') }}
                  </ComboboxItem>
                  <ComboboxItem
                    v-for="option in parentOptions"
                    :key="option.value"
                    :value="option.value"
                    :text-value="option.name"
                  >
                    {{ option.label }}
                  </ComboboxItem>
                  <ComboboxEmpty class="py-6 text-center text-sm text-muted-foreground">
                    {{ t('system.resources.parentNoMatch') }}
                  </ComboboxEmpty>
                </ComboboxViewport>
              </ComboboxList>
            </Combobox>
          </div>
          <div class="grid gap-1.5">
            <Label for="res-sort">{{ t('system.resources.sort') }}</Label>
            <Input id="res-sort" v-model.number="form.sort" type="number" />
          </div>
          <div class="grid gap-1.5">
            <Label for="res-icon">{{ t('system.resources.icon') }}</Label>
            <Combobox v-model="iconSelection" v-model:open="iconPickerOpen" :ignore-filter="true">
              <ComboboxAnchor class="w-full">
                <ComboboxTrigger
                  id="res-icon"
                  class="flex h-9 w-full items-center justify-between gap-2 rounded-md border border-input bg-transparent px-3 py-2 text-sm shadow-xs outline-none transition-[color,box-shadow] focus-visible:border-ring focus-visible:ring-[3px] focus-visible:ring-ring/50 [&_svg]:shrink-0"
                >
                  <component :is="selectedIconComponent" v-if="selectedIconComponent" class="size-4 text-muted-foreground" />
                  <CircleOffIcon v-else class="size-4 text-muted-foreground" />
                  <span class="truncate">{{ iconSelection === '__none__' ? t('system.common.noIcon') : iconSelection }}</span>
                  <ChevronDownIcon class="ml-auto size-4 opacity-50" />
                </ComboboxTrigger>
              </ComboboxAnchor>
              <ComboboxList class="w-[330px] p-0">
                <ComboboxInput v-model="iconQuery" :display-value="() => ''" :placeholder="t('system.resources.iconSearch')" />
                <div v-if="pagedIconOptions.length" class="grid grid-cols-5 gap-1 p-2">
                  <button
                    v-for="option in pagedIconOptions"
                    :key="option.value"
                    type="button"
                    :title="`${option.value === '__none__' ? t('system.common.noIcon') : option.value} · ${option.label}`"
                    class="flex h-14 flex-col items-center justify-center gap-1 rounded-md border text-xs transition-colors"
                    :class="iconSelection === option.value
                      ? 'border-primary bg-primary/10 text-primary'
                      : 'border-transparent text-muted-foreground hover:border-border hover:bg-accent hover:text-accent-foreground'"
                    @click="selectIcon(option.value)"
                  >
                    <component :is="option.component" class="size-5" />
                    <span class="w-full truncate px-1 text-center text-[10px] leading-none">
                      {{ option.value === '__none__' ? t('system.common.noIcon') : option.value }}
                    </span>
                  </button>
                </div>
                <div v-else class="py-8 text-center text-sm text-muted-foreground">
                  {{ t('system.resources.iconNoMatch') }}
                </div>
                <div class="flex items-center justify-between border-t px-2 py-1.5 text-xs text-muted-foreground">
                  <span>{{ t('system.resources.iconPage', { page: iconPage, pages: iconPageCount, count: iconGridOptions.length }) }}</span>
                  <div class="flex items-center gap-1">
                    <button
                      type="button"
                      class="flex size-6 items-center justify-center rounded border border-transparent hover:border-border hover:bg-accent disabled:opacity-40"
                      :disabled="iconPage <= 1"
                      @click="iconPage--"
                    >
                      <ChevronLeftIcon class="size-3.5" />
                    </button>
                    <button
                      v-for="page in iconPageCount"
                      :key="page"
                      type="button"
                      class="flex size-6 items-center justify-center rounded border text-xs"
                      :class="page === iconPage
                        ? 'border-primary bg-primary/10 text-primary'
                        : 'border-transparent hover:border-border hover:bg-accent'"
                      @click="iconPage = page"
                    >
                      {{ page }}
                    </button>
                    <button
                      type="button"
                      class="flex size-6 items-center justify-center rounded border border-transparent hover:border-border hover:bg-accent disabled:opacity-40"
                      :disabled="iconPage >= iconPageCount"
                      @click="iconPage++"
                    >
                      <ChevronRightIcon class="size-3.5" />
                    </button>
                  </div>
                </div>
              </ComboboxList>
            </Combobox>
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
  </BasicPage>
</template>

<route lang="yaml">
meta:
  auth: true
</route>
