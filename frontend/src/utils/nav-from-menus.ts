import { FolderIcon } from '@lucide/vue'

import type { NavGroup, NavItem, NavSubItem } from '@/components/app-sidebar/types'
import type { MenuNode } from '@/services/api/auth.api'

import { iconComponents } from '@/constants/icon-options'

const iconMap: Record<string, any> = iconComponents

/**
 * Converts the menu tree returned by /api/auth/me into sidebar navigation groups.
 */
export function navGroupsFromMenus(menus: MenuNode[], title = 'System Management'): NavGroup[] {
  if (!menus.length)
    return []

  const items: NavItem[] = menus.map((group) => {
    const children: NavSubItem[] = (group.children || []).map(child => ({
      title: child.name,
      url: child.route,
      icon: iconMap[child.icon || ''],
    }))
    return {
      title: group.name,
      icon: iconMap[group.icon || ''] || FolderIcon,
      items: children,
    }
  })

  return [{ title, items }]
}
