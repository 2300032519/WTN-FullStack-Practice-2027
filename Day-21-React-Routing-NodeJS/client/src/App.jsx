import { Route, Routes } from 'react-router-dom'
import { AuthProvider } from './context/AuthProvider'
import { ThemeProvider } from './context/ThemeProvider'
import Layout from './components/Layout'
import ProtectedRoute from './components/ProtectedRoute'
import Home from './pages/Home'
import About from './pages/About'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import NotFound from './pages/NotFound'
import StudentsLayout from './pages/students/StudentsLayout'
import StudentList from './pages/students/StudentList'
import StudentDetails from './pages/students/StudentDetails'
import StudentProfile from './pages/students/StudentProfile'
import StudentMarks from './pages/students/StudentMarks'
import CoursesLayout from './pages/courses/CoursesLayout'
import CourseList from './pages/courses/CourseList'
import CourseDetails from './pages/courses/CourseDetails'

function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <Routes>
          <Route element={<Layout />}>
            <Route index element={<Home />} />

            {/* NESTED routes: the children are shown in the <Outlet /> of their parent */}
            <Route path="students" element={<StudentsLayout />}>
              <Route index element={<StudentList />} />
              {/* DYNAMIC route: ":id" matches /students/1, /students/2, ... */}
              <Route path=":id" element={<StudentDetails />}>
                <Route index element={<StudentProfile />} />
                <Route path="marks" element={<StudentMarks />} />
              </Route>
            </Route>

            <Route path="courses" element={<CoursesLayout />}>
              <Route index element={<CourseList />} />
              <Route path=":courseId" element={<CourseDetails />} />
            </Route>

            <Route path="about" element={<About />} />
            <Route path="login" element={<Login />} />
            <Route
              path="dashboard"
              element={
                <ProtectedRoute>
                  <Dashboard />
                </ProtectedRoute>
              }
            />
            <Route path="*" element={<NotFound />} />
          </Route>
        </Routes>
      </AuthProvider>
    </ThemeProvider>
  )
}

export default App
