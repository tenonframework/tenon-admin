<script setup lang="ts">
import { PlusIcon, RefreshCwIcon, SearchIcon, ShieldCheckIcon, Trash2Icon } from '@lucide/vue'
import { computed, onMounted, reactive, ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { toast } from 'vue-sonner'

import type { SelectionItem, SysUser } from '@/services/api/system.api'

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
import {
  assignUserRoles,
  createUser,
  deleteUser,
  fetchUserRoleOptions,
  fetchUsers,
  updateUser,
} from '@/services/api/system.api'

const { t } = useI18n()
const { hasPermission } = usePermission()

const canCreate = computed(() => hasPermission('user:add'))
const canEdit = computed(() => hasPermission('user:edit'))
const canDelete = computed(() => hasPermission('user:delete'))
const canAssignRoles = computed(() => hasPermission('user:allotRole'))
const hasRowActions = computed(() => canEdit.value || canDelete.value || canAssignRoles.value)

const USER_TYPES = [
  { value: 'ROOT', labelKey: 'system.users.userTypes.root' },
  { value: 'ADMIN', labelKey: 'system.users.userTypes.admin' },
  { value: 'USER', labelKey: 'system.users.userTypes.user' },
] as const

const loading = ref(false)
const rows = ref<SysUser[]>([])
const total = ref(0)
const page = ref(1)
const pageSize = 10
const keyword = ref('')

const formOpen = ref(false)
const editingId = ref<number | null>(null)
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  mobile: '',
  userType: 'ADMIN',
  status: 1,
})

const roleDialogOpen = ref(false)
const roleTarget = ref<SysUser | null>(null)
const roleOptions = ref<SelectionItem[]>([])

const deleteOpen = ref(false)
const deleteTarget = ref<SysUser | null>(null)

function askDelete(row: SysUser) {
  deleteTarget.value = row
  deleteOpen.value = true
}

async function load() {
  loading.value = true
  try {
    const res = await fetchUsers({ page: page.value, pageSize, keyword: keyword.value })
    rows.value = res.data.list
    total.value = res.data.total
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.users.loadFailed'))
  }
  finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    username: '',
    password: '',
    nickname: '',
    email: '',
    mobile: '',
    userType: 'ADMIN',
    status: 1,
  })
  formOpen.value = true
}

function openEdit(row: SysUser) {
  editingId.value = row.id
  Object.assign(form, {
    username: row.username,
    password: '',
    nickname: row.nickname || '',
    email: row.email || '',
    mobile: row.mobile || '',
    userType: USER_TYPES.some(type => type.value === row.userType) ? row.userType : 'ADMIN',
    status: row.status,
  })
  formOpen.value = true
}

async function submitForm() {
  try {
    if (editingId.value === null) {
      await createUser({ ...form })
      toast.success(t('system.users.created'))
    }
    else {
      const payload: any = { ...form }
      if (!payload.password)
        delete payload.password
      await updateUser(editingId.value, payload)
      toast.success(t('system.users.updated'))
    }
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
    await deleteUser(deleteTarget.value.id)
    toast.success(t('system.users.deleted'))
    await load()
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.common.deleteFailed'))
  }
  finally {
    deleteTarget.value = null
  }
}

async function openRoles(row: SysUser) {
  roleTarget.value = row
  try {
    const res = await fetchUserRoleOptions(row.id)
    roleOptions.value = res.data
    roleDialogOpen.value = true
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.users.loadRolesFailed'))
  }
}

async function saveRoles() {
  if (!roleTarget.value)
    return
  try {
    await assignUserRoles(roleTarget.value.id, roleOptions.value.filter(item => item.checked).map(item => item.id))
    toast.success(t('system.users.assignSaved'))
    roleDialogOpen.value = false
  }
  catch (error: any) {
    toast.error(error?.data?.message || t('system.users.assignFailed'))
  }
}

onMounted(load)
</script>

<template>
  <BasicPage :title="t('system.users.title')" :description="t('system.users.description')" sticky>
    <template #actions>
      <Button variant="outline" @click="load">
        <RefreshCwIcon />
        {{ t('system.common.refresh') }}
      </Button>
      <Button v-if="canCreate" @click="openCreate">
        <PlusIcon />
        {{ t('system.users.create') }}
      </Button>
    </template>

    <div class="flex items-center gap-2 mb-4">
      <div class="relative w-64">
        <SearchIcon class="absolute left-2.5 top-2.5 size-4 text-muted-foreground" />
        <Input
          v-model="keyword"
          name="user-search"
          autocomplete="off"
          class="pl-8"
          :placeholder="t('system.users.searchPlaceholder')"
          @keyup.enter="load"
        />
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
            <TableHead>{{ t('system.users.username') }}</TableHead>
            <TableHead>{{ t('system.users.nickname') }}</TableHead>
            <TableHead>{{ t('system.users.email') }}</TableHead>
            <TableHead>{{ t('system.users.type') }}</TableHead>
            <TableHead>{{ t('system.users.status') }}</TableHead>
            <TableHead>{{ t('system.users.lastLogin') }}</TableHead>
            <TableHead v-if="hasRowActions" class="text-right">
              {{ t('system.common.actions') }}
            </TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          <TableRow v-for="row in rows" :key="row.id">
            <TableCell>{{ row.id }}</TableCell>
            <TableCell class="font-medium">
              {{ row.username }}
            </TableCell>
            <TableCell>{{ row.nickname }}</TableCell>
            <TableCell>{{ row.email }}</TableCell>
            <TableCell>
              <Badge variant="outline">
                {{ row.userType }}
              </Badge>
            </TableCell>
            <TableCell>
              <Badge :variant="row.status === 1 ? 'default' : 'destructive'">
                {{ row.status === 1 ? t('system.common.enabled') : t('system.common.disabled') }}
              </Badge>
            </TableCell>
            <TableCell>{{ row.lastLoginTime || '-' }}</TableCell>
            <TableCell v-if="hasRowActions" class="text-right">
              <div class="flex items-center justify-end gap-1">
                <Button v-if="canAssignRoles" variant="ghost" size="sm" @click="openRoles(row)">
                  <ShieldCheckIcon />
                  {{ t('system.users.assign') }}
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
            <TableCell :colspan="hasRowActions ? 8 : 7" class="text-center text-muted-foreground py-8">
              {{ t('system.users.empty') }}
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
          <DialogTitle>{{ editingId === null ? t('system.users.create') : t('system.users.edit') }}</DialogTitle>
          <DialogDescription>{{ t('system.users.formDescription') }}</DialogDescription>
        </DialogHeader>
        <div class="grid gap-3 py-2">
          <div class="grid gap-1.5">
            <Label for="user-username">{{ t('system.users.username') }}</Label>
            <Input id="user-username" v-model="form.username" :disabled="editingId !== null" autocomplete="off" />
          </div>
          <div class="grid gap-1.5">
            <Label for="user-password">{{ editingId === null ? t('system.users.password') : t('system.users.passwordKeep') }}</Label>
            <Input id="user-password" v-model="form.password" type="password" autocomplete="new-password" />
          </div>
          <div class="grid gap-1.5">
            <Label for="user-nickname">{{ t('system.users.nickname') }}</Label>
            <Input id="user-nickname" v-model="form.nickname" autocomplete="off" />
          </div>
          <div class="grid gap-1.5">
            <Label for="user-email">{{ t('system.users.email') }}</Label>
            <Input id="user-email" v-model="form.email" autocomplete="off" />
          </div>
          <div class="grid gap-1.5">
            <Label for="user-mobile">{{ t('system.users.mobile') }}</Label>
            <Input id="user-mobile" v-model="form.mobile" autocomplete="off" />
          </div>
          <div class="grid gap-1.5">
            <Label for="user-type">{{ t('system.users.userType') }}</Label>
            <Select v-model="form.userType">
              <SelectTrigger id="user-type" class="w-full">
                <SelectValue :placeholder="t('system.users.selectUserType')" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem v-for="type in USER_TYPES" :key="type.value" :value="type.value">
                  {{ type.value }} · {{ t(type.labelKey) }}
                </SelectItem>
              </SelectContent>
            </Select>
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
        {{ t('system.users.delete') }}
      </template>
      <template #description>
        {{ t('system.common.deleteConfirm', { label: t('system.users.delete'), name: deleteTarget?.username }) }}
      </template>
    </ConfirmDialog>

    <Dialog v-model:open="roleDialogOpen">
      <DialogContent>
        <DialogHeader>
          <DialogTitle>{{ t('system.users.assignTitle', { username: roleTarget?.username }) }}</DialogTitle>
          <DialogDescription>{{ t('system.users.assignDescription') }}</DialogDescription>
        </DialogHeader>
        <div class="grid gap-2 py-2">
          <label v-for="item in roleOptions" :key="item.id" class="flex items-center gap-2 text-sm">
            <Checkbox v-model="item.checked" />
            {{ item.name }}
          </label>
        </div>
        <DialogFooter>
          <Button variant="outline" @click="roleDialogOpen = false">
            {{ t('system.common.cancel') }}
          </Button>
          <Button @click="saveRoles">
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
