import { Routes, Route } from 'react-router-dom'
import Navbar from './components/Navbar'
import HomePage from './pages/HomePage'
import LinksPage from './pages/LinksPage'
import ToastContainer from './components/ToastContainer'
import { useToast } from './hooks/useToast'

export default function App() {
  const { toasts, addToast, removeToast } = useToast()

  return (
    <>
      <Navbar />
      <main className="main-content">
        <Routes>
          <Route path="/" element={<HomePage addToast={addToast} />} />
          <Route path="/enlaces" element={<LinksPage addToast={addToast} />} />
        </Routes>
      </main>
      <ToastContainer toasts={toasts} removeToast={removeToast} />
    </>
  )
}
