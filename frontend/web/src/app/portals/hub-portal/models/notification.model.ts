export interface NotificationAction {
  type: 'navigate' | 'external' | 'modal';
  route?: string;
  label: string;
  externalUrl?: string;
  modalId?: string;
}

export interface Notification {
  id: string;
  type: NotificationType;
  title: string;
  message: string;
  timestamp: string;
  isRead: boolean;
  priority: NotificationPriority;
  action?: NotificationAction;
}

export enum NotificationType {
  USER = 'user',
  WARNING = 'warning',
  SUCCESS = 'success',
  INFO = 'info',
  ERROR = 'error',
  SYSTEM = 'system'
}

export enum NotificationPriority {
  LOW = 'low',
  MEDIUM = 'medium',
  HIGH = 'high',
  URGENT = 'urgent'
}

export interface NotificationsResponse {
  notifications: Notification[];
  unreadCount: number;
  totalCount: number;
}

export interface NotificationFilters {
  type?: NotificationType;
  priority?: NotificationPriority;
  isRead?: boolean;
  dateFrom?: string;
  dateTo?: string;
  page?: number;
  limit?: number;
}

export interface MarkNotificationReadRequest {
  notificationIds: string[];
}

export interface CreateNotificationRequest {
  type: NotificationType;
  title: string;
  message: string;
  priority: NotificationPriority;
  action?: NotificationAction;
  userId?: string;
  tenantId?: string;
}
