import { useState } from 'react'
import api from '../api/axios'
import { useToast } from '../context/ToastContext'
import { DoctorIcon, XIcon } from './Icons'
import DatePicker from './DatePicker'

export default function BookingModal({ doctor, onClose, onSuccess }) {
  const toast = useToast()
  const [form, setForm] = useState({ appointmentDate: '', appointmentTime: '', reason: '' })
  const [loading, setLoading] = useState(false)

  const timeSlots = doctor.availableSlots?.length
    ? doctor.availableSlots
    : ['09:00 AM', '09:30 AM', '10:00 AM', '10:30 AM', '11:00 AM', '02:00 PM', '02:30 PM', '03:00 PM']

  const handleSubmit = async (e) => {
    e.preventDefault()
    if (!form.appointmentDate || !form.appointmentTime || !form.reason) {
      toast.error('Please fill in all fields')
      return
    }
    setLoading(true)
    try {
      await api.post('/appointments', { doctorId: doctor.id, ...form })
      toast.success('Appointment booked successfully!')
      onSuccess()
      onClose()
    } catch (err) {
      toast.error(err.response?.data?.message || 'Booking failed')
    } finally {
      setLoading(false)
    }
  }

  const tomorrow = new Date()
  tomorrow.setDate(tomorrow.getDate() + 1)
  const minDate = tomorrow.toISOString().split('T')[0]

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header">
          <h2>Book Appointment</h2>
          <button className="modal-close" onClick={onClose}><XIcon size={18} /></button>
        </div>

        <div className="modal-doctor-info">
          <div className="modal-avatar">
            {doctor.imageUrl
              ? <img src={doctor.imageUrl} alt={doctor.name} />
              : <DoctorIcon size={24} />
            }
          </div>
          <div>
            <div className="modal-doctor-name">{doctor.name}</div>
            <div className="modal-doctor-spec">{doctor.specialty} &middot; {doctor.hospital}</div>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="modal-form">
          <div className="form-group">
            <label className="form-label">Date</label>
            <DatePicker
              value={form.appointmentDate}
              onChange={(val) => setForm({ ...form, appointmentDate: val })}
              min={minDate}
            />
          </div>

          <div className="form-group">
            <label className="form-label">Time Slot</label>
            <div className="slot-grid">
              {timeSlots.map((slot) => (
                <button
                  key={slot}
                  type="button"
                  className={`slot-btn ${form.appointmentTime === slot ? 'selected' : ''}`}
                  onClick={() => setForm({ ...form, appointmentTime: slot })}
                >
                  {slot}
                </button>
              ))}
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Reason for Visit</label>
            <textarea
              className="form-input"
              rows={3}
              placeholder="Brief description of your concern..."
              value={form.reason}
              onChange={(e) => setForm({ ...form, reason: e.target.value })}
              required
            />
          </div>

          <div className="modal-actions">
            <button type="button" className="btn btn-ghost" onClick={onClose}>Cancel</button>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Booking...' : 'Confirm Booking'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
