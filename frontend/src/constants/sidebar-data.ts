import type { NavGroup, NavItem } from '@/components/app-sidebar/types'

type SidebarLink = Extract<NavItem, { url: string }>

// 导航菜单由后端 /api/auth/me 返回的 menus 动态生成，不再保留模板示例导航。
export const settingsNavItems: SidebarLink[] = []

export const navData: NavGroup[] = []

export const otherPages: NavGroup[] = []
