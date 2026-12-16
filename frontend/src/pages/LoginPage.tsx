import { useState, type FormEvent } from 'react'
import { login, type UsuarioLogado } from '../api/auth'
import { mensagemDoErro } from '../api/http'

type LoginPageProps = {
  onLogin: (usuario: UsuarioLogado) => void
}

export function LoginPage({ onLogin }: LoginPageProps) {
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState<string | null>(null)
  const [enviando, setEnviando] = useState(false)

  async function entrar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErro(null)
    setEnviando(true)
    try {
      const usuario = await login({ email, senha })
      onLogin(usuario)
    } catch (falha) {
      setErro(mensagemDoErro(falha))
    } finally {
      setEnviando(false)
    }
  }

  return (
    <main className="auth-page">
      <section className="auth-card">
        <div className="auth-brand">
          <span className="brand-mark" aria-hidden="true">
            AF
          </span>
          <div>
            <p className="brand-name">Agendamento Fácil</p>
            <p className="brand-subtitle">Salão &amp; Clínica</p>
          </div>
        </div>

        <h1>Acesso do dono</h1>
        <p className="auth-subtitle">
          Entre com as credenciais configuradas para gerenciar a agenda e os cadastros.
        </p>

        <form className="auth-form" onSubmit={entrar}>
          <div className="field">
            <label htmlFor="login-email">E-mail</label>
            <input
              id="login-email"
              name="email"
              type="email"
              autoComplete="username"
              value={email}
              onChange={(evento) => setEmail(evento.target.value)}
              disabled={enviando}
              required
              autoFocus
            />
          </div>

          <div className="field">
            <label htmlFor="login-senha">Senha</label>
            <input
              id="login-senha"
              name="senha"
              type="password"
              autoComplete="current-password"
              value={senha}
              onChange={(evento) => setSenha(evento.target.value)}
              disabled={enviando}
              required
            />
          </div>

          {erro && (
            <p className="alert alert-error" role="alert">
              {erro}
            </p>
          )}

          <button className="button button-primary auth-submit" type="submit" disabled={enviando}>
            {enviando ? 'Entrando...' : 'Entrar'}
          </button>
        </form>
      </section>
    </main>
  )
}
