import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import App from './App'
import './styles/tema.css'
import './styles/layout.css'
import './index.css'
import './styles/controles.css'
import './styles/cadastros.css'
import './styles/componentes.css'
import './styles/semana.css'
import './styles/autenticacao.css'
import './styles/apresentacao.css'
import './styles/apresentacao-previa.css'
import './styles/apresentacao-secoes.css'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
