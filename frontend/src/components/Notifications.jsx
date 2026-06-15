import { useCallback, useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import api from '../api/axios'
import { useAuth } from '../context/AuthContext'
import { BellIcon, CalendarIcon, CheckCircleIcon, XIcon } from './Icons'
import './Notifications.css'

const typeIcons = {
  APPOINTMENT_REQUESTED: CalendarIcon,
  APPOINTMENT_CONFIRMED: CheckCircleIcon,
  APPOINTMENT_CANCELLED: XIcon,
  APPOINTMENT_COMPLETED: CheckCircleIcon,
}

function formatTime(value) {
  if (!value) return ''
  const date = new Date(value)
  const seconds = Math.floor((Date.now() - date.getTime()) / 1000)
  if (seconds < 60) return 'Just now'
  if (seconds < 3600) return `${Math.floor(seconds / 60)}m ago`
  if (seconds < 86400) return `${Math.floor(seconds / 3600)}h ago`
  if (seconds < 604800) return `${Math.floor(seconds / 86400)}d ago`
  return date.toLocaleDateString()
}

export default function Notifications() {
  const { user } = useAuth()
  const navigate = useNavigate()
  const containerRef = useRef(null)
  const [open, setOpen] = useState(false)
  const [notifications, setNotifications] = useState([])
  const [unreadCount, setUnreadCount] = useState(0)
  const [loading, setLoading] = useState(false)

  const fetchNotifications = useCallback(async (showLoading = false) => {
    if (!user) return
    if (showLoading) setLoading(true)
    try {
      const [notificationsRes, countRes] = await Promise.all([
        api.get('/notifications?page=0&size=20'),
        api.get('/notifications/unread-count'),
      ])
      const items = notificationsRes.data.data.content
      setNotifications(items)
      setUnreadCount(countRes.data.data.count)
    } catch {
      // The global auth interceptor handles expired sessions.
    } finally {
      if (showLoading) setLoading(false)
    }
  }, [user])

  useEffect(() => {
    if (!user) {
      setNotifications([])
      setUnreadCount(0)
      setOpen(false)
      return undefined
    }

    fetchNotifications()
    const interval = window.setInterval(() => fetchNotifications(), 30000)
    return () => window.clearInterval(interval)
  }, [user, fetchNotifications])

  useEffect(() => {
    const handleOutsideClick = (event) => {
      if (containerRef.current && !containerRef.current.contains(event.target)) {
        setOpen(false)
      }
    }
    document.addEventListener('mousedown', handleOutsideClick)
    return () => document.removeEventListener('mousedown', handleOutsideClick)
  }, [])

  const togglePanel = () => {
    const nextOpen = !open
    setOpen(nextOpen)
    if (nextOpen) fetchNotifications(true)
  }

  const markAsRead = async (notification) => {
    if (!notification.read) {
      try {
        await api.patch(`/notifications/${notification.id}/read`)
        setNotifications((current) => current.map((item) => (
          item.id === notification.id ? { ...item, read: true } : item
        )))
        setUnreadCount((count) => Math.max(0, count - 1))
      } catch {
        return
      }
    }

    setOpen(false)
    navigate(user.role === 'DOCTOR' ? '/doctor/dashboard' : '/patient/dashboard')
  }

  const markAllAsRead = async () => {
    try {
      await api.patch('/notifications/read-all')
      setNotifications((current) => current.map((item) => ({ ...item, read: true })))
      setUnreadCount(0)
    } catch {
      // Keep the current unread state if the request fails.
    }
  }

  return (
    <div className="notifications" ref={containerRef}>
      <button
        className="notification-trigger"
        onClick={togglePanel}
        aria-label={`Notifications${unreadCount ? `, ${unreadCount} unread` : ''}`}
        aria-expanded={open}
      >
        <BellIcon size={19} />
        {unreadCount > 0 && (
          <span className="notification-count">{unreadCount > 99 ? '99+' : unreadCount}</span>
        )}
      </button>

      {open && (
        <div className="notification-panel">
          <div className="notification-header">
            <div>
              <h3>Notifications</h3>
              <span>{unreadCount ? `${unreadCount} unread` : 'You are all caught up'}</span>
            </div>
            {unreadCount > 0 && (
              <button onClick={markAllAsRead}>Mark all read</button>
            )}
          </div>

          <div className="notification-list">
            {loading && notifications.length === 0 ? (
              <div className="notification-empty">Loading notifications...</div>
            ) : notifications.length === 0 ? (
              <div className="notification-empty">
                <BellIcon size={28} />
                <p>No notifications yet</p>
              </div>
            ) : notifications.map((notification) => {
              const Icon = typeIcons[notification.type] || BellIcon
              return (
                <button
                  key={notification.id}
                  className={`notification-item ${notification.read ? '' : 'unread'}`}
                  onClick={() => markAsRead(notification)}
                >
                  <span className={`notification-type-icon type-${notification.type.toLowerCase()}`}>
                    <Icon size={16} />
                  </span>
                  <span className="notification-content">
                    <strong>{notification.title}</strong>
                    <span>{notification.message}</span>
                    <time>{formatTime(notification.createdAt)}</time>
                  </span>
                  {!notification.read && <span className="notification-unread-dot" />}
                </button>
              )
            })}
          </div>
        </div>
      )}
    </div>
  )
}
