import Header from './components/Header'
import Footer from './components/Footer'
import StudentList from './components/StudentList'
import StudentDetails from './components/StudentDetails'
import { students } from './data/students'
import './App.css'

// App only arranges the components: Header, StudentDetails, StudentList and Footer.
function App() {
  return (
    <div className="app">
      <Header />
      <main>
        {/* The first student is shown in detail */}
        <StudentDetails student={students[0]} />
        {/* All 5 students are shown as cards */}
        <StudentList students={students} />
      </main>
      <Footer />
    </div>
  )
}

export default App
