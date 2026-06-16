import { useState, useMemo, useRef, useEffect } from 'react'
import { ChevronLeftIcon, ChevronRightIcon, CalendarIcon } from './Icons'
import './DatePicker.css'

const DAYS = ['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat']
const MONTHS = ['January','February','March','April','May','June',
                'July','August','September','October','November','December']

export default function DatePicker({ value, onChange, min }) {
  const rootRef = useRef(null)
  const [open, setOpen] = useState(false)

  useEffect(() => {
    const handleClick = (e) => {
      if (rootRef.current && !rootRef.current.contains(e.target)) {
        setOpen(false)
      }
    }
    document.addEventListener('mousedown', handleClick)
    return () => document.removeEventListener('mousedown', handleClick)
  }, [])

  const today = useMemo(() => {
    const d = new Date()
    d.setHours(0,0,0,0)
    return d
  }, [])

  const minDate = useMemo(() => {
    if (min) {
      const d = new Date(min)
      d.setHours(0,0,0,0)
      return d
    }
    const d = new Date(today)
    d.setDate(d.getDate() + 1)
    return d
  }, [min, today])

  const selectedDate = useMemo(() => {
    if (!value) return null
    const d = new Date(value + 'T00:00:00')
    d.setHours(0,0,0,0)
    return d
  }, [value])

  const [viewDate, setViewDate] = useState(() => {
    if (selectedDate) return new Date(selectedDate)
    return new Date(today.getFullYear(), today.getMonth(), 1)
  })

  const year = viewDate.getFullYear()
  const month = viewDate.getMonth()

  const daysInMonth = new Date(year, month + 1, 0).getDate()
  const firstDayOfWeek = new Date(year, month, 1).getDay()

  const calendarDays = useMemo(() => {
    const cells = []
    for (let i = 0; i < firstDayOfWeek; i++) {
      cells.push(null)
    }
    for (let d = 1; d <= daysInMonth; d++) {
      cells.push(new Date(year, month, d))
    }
    return cells
  }, [year, month, daysInMonth, firstDayOfWeek])

  const prevMonth = () => {
    const prev = new Date(year, month - 1, 1)
    if (prev.getFullYear() < minDate.getFullYear() ||
        (prev.getFullYear() === minDate.getFullYear() && prev.getMonth() < minDate.getMonth())) {
      return
    }
    setViewDate(prev)
  }

  const nextMonth = () => setViewDate(new Date(year, month + 1, 1))

  const canGoPrev = useMemo(() => {
    const prev = new Date(year, month - 1, 1)
    return prev.getFullYear() > minDate.getFullYear() ||
      (prev.getFullYear() === minDate.getFullYear() && prev.getMonth() >= minDate.getMonth())
  }, [year, month, minDate])

  const selectDay = (d) => {
    if (!d) return
    if (d < minDate) return
    const y = d.getFullYear()
    const m = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    onChange(`${y}-${m}-${day}`)
    setOpen(false)
  }

  const isSelected = (d) => {
    if (!d || !selectedDate) return false
    return d.getTime() === selectedDate.getTime()
  }

  const isDisabled = (d) => {
    if (!d) return true
    return d < minDate
  }

  const isToday = (d) => {
    if (!d) return false
    return d.getTime() === today.getTime()
  }

  const displayValue = value
    ? new Date(value + 'T00:00:00').toLocaleDateString('en-US', {
        weekday: 'short', month: 'short', day: 'numeric', year: 'numeric'
      })
    : ''

  return (
    <div className={`dp-root ${open ? 'dp-open' : ''}`} ref={rootRef}>
      <button type="button" className="dp-trigger" onClick={() => setOpen(!open)}>
        <CalendarIcon size={16} />
        <span className={displayValue ? 'dp-trigger-text' : 'dp-placeholder'}>
          {displayValue || 'Select a date'}
        </span>
      </button>
      {open && (
        <div className="dp-dropdown">
          <div className="dp-header">
            <button
              type="button"
              className={`dp-nav ${!canGoPrev ? 'dp-nav-disabled' : ''}`}
              onClick={prevMonth}
              disabled={!canGoPrev}
            >
              <ChevronLeftIcon size={16} />
            </button>
            <span className="dp-title">{MONTHS[month]} {year}</span>
            <button type="button" className="dp-nav" onClick={nextMonth}>
              <ChevronRightIcon size={16} />
            </button>
          </div>
          <div className="dp-weekdays">
            {DAYS.map((d) => (
              <span key={d} className="dp-weekday">{d}</span>
            ))}
          </div>
          <div className="dp-grid">
            {calendarDays.map((d, i) => (
              <button
                key={i}
                type="button"
                className={`dp-day ${!d ? 'dp-empty' : ''} ${isSelected(d) ? 'dp-selected' : ''} ${isDisabled(d) ? 'dp-disabled' : ''} ${isToday(d) ? 'dp-today' : ''}`}
                onClick={() => selectDay(d)}
                disabled={isDisabled(d) || !d}
              >
                {d ? d.getDate() : ''}
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
