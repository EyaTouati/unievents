import { Routes, Route, Navigate } from 'react-router-dom'
import Navbar from './components/Navbar.jsx'
import ProtectedRoute from './components/ProtectedRoute.jsx'

// Étudiant 1 : utilisateurs
import LoginPage from './pages/auth/LoginPage.jsx'
import RegisterPage from './pages/auth/RegisterPage.jsx'
import ProfilePage from './pages/auth/ProfilePage.jsx'
import AdminUsersPage from './pages/auth/AdminUsersPage.jsx'

// Étudiant 2 : événements et catégories
import EventsPage from './pages/events/EventsPage.jsx'
import EventDetailPage from './pages/events/EventDetailPage.jsx'
import EventFormPage from './pages/events/EventFormPage.jsx'
import MyEventsPage from './pages/events/MyEventsPage.jsx'
import AdminCategoriesPage from './pages/events/AdminCategoriesPage.jsx'
import AdminEventsPage from './pages/events/AdminEventsPage.jsx'

// Étudiant 3 : inscriptions, notifications, tableaux de bord
import MyRegistrationsPage from './pages/registrations/MyRegistrationsPage.jsx'
import EventRegistrationsPage from './pages/registrations/EventRegistrationsPage.jsx'
import NotificationsPage from './pages/registrations/NotificationsPage.jsx'
import DashboardPage from './pages/registrations/DashboardPage.jsx'

export default function App() {
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          {/* Public */}
          <Route path="/" element={<EventsPage />} />
          <Route path="/events/:id" element={<EventDetailPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          {/* Tous les utilisateurs connectés */}
          <Route path="/profile" element={<ProtectedRoute><ProfilePage /></ProtectedRoute>} />
          <Route path="/dashboard" element={<ProtectedRoute><DashboardPage /></ProtectedRoute>} />
          <Route path="/notifications" element={<ProtectedRoute><NotificationsPage /></ProtectedRoute>} />

          {/* Étudiant */}
          <Route path="/my-registrations" element={<ProtectedRoute roles={['STUDENT']}><MyRegistrationsPage /></ProtectedRoute>} />

          {/* Organisateur */}
          <Route path="/organizer/events" element={<ProtectedRoute roles={['ORGANIZER', 'ADMIN']}><MyEventsPage /></ProtectedRoute>} />
          <Route path="/organizer/events/new" element={<ProtectedRoute roles={['ORGANIZER', 'ADMIN']}><EventFormPage /></ProtectedRoute>} />
          <Route path="/organizer/events/:id/edit" element={<ProtectedRoute roles={['ORGANIZER', 'ADMIN']}><EventFormPage /></ProtectedRoute>} />
          <Route path="/organizer/events/:id/registrations" element={<ProtectedRoute roles={['ORGANIZER', 'ADMIN']}><EventRegistrationsPage /></ProtectedRoute>} />

          {/* Administrateur */}
          <Route path="/admin/users" element={<ProtectedRoute roles={['ADMIN']}><AdminUsersPage /></ProtectedRoute>} />
          <Route path="/admin/categories" element={<ProtectedRoute roles={['ADMIN']}><AdminCategoriesPage /></ProtectedRoute>} />
          <Route path="/admin/events" element={<ProtectedRoute roles={['ADMIN']}><AdminEventsPage /></ProtectedRoute>} />

          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </main>
    </>
  )
}
