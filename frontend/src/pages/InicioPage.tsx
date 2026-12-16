import { useEffect, useState } from 'react'
import { listarAgendamentosPeriodo, type Agendamento } from '../api/agendamentos'
import { mensagemDoErro } from '../api/http'
import { ErroBanner } from '../components/ErroBanner'
import { EstadoVazio } from '../components/EstadoVazio'
import { StatusBadge } from '../components/StatusBadge'
import {
  dataLocalHoje,
  formatarHora,
  horaLocalAgora,
} from '../shared/dataHora'
import { resumirDia, saudacaoPorHora } from '../shared/painelDia'

type InicioPageProps = {
  onAbrirAgenda: () => void
  onAbrirSemana: () => void
  onNovoAgendamento: () => void
}

const FORMATADOR_MOEDA = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
})

const FORMATADOR_DATA = new Intl.DateTimeFormat('pt-BR', {
  weekday: 'long',
  day: 'numeric',
  month: 'long',
})

function formatarDataPainel(dataIso: string): string {
  const [ano, mes, dia] = dataIso.split('-').map(Number)
  const texto = FORMATADOR_DATA.format(new Date(ano, (mes || 1) - 1, dia || 1))
  return texto.charAt(0).toUpperCase() + texto.slice(1)
}

export function InicioPage({
  onAbrirAgenda,
  onAbrirSemana,
  onNovoAgendamento,
}: InicioPageProps) {
  const [agora, setAgora] = useState(() => ({
    data: dataLocalHoje(),
    hora: horaLocalAgora(),
  }))
  const [agendamentos, setAgendamentos] = useState<Agendamento[]>([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    const temporizador = window.setInterval(() => {
      setAgora({ data: dataLocalHoje(), hora: horaLocalAgora() })
    }, 60000)
    return () => window.clearInterval(temporizador)
  }, [])

  useEffect(() => {
    let ativo = true
    setCarregando(true)
    listarAgendamentosPeriodo(agora.data, agora.data)
      .then((lista) => {
        if (ativo) {
          setAgendamentos(lista)
          setErro(null)
        }
      })
      .catch((excecao) => {
        if (ativo) {
          setAgendamentos([])
          setErro(mensagemDoErro(excecao))
        }
      })
      .finally(() => {
        if (ativo) {
          setCarregando(false)
        }
      })
    return () => {
      ativo = false
    }
  }, [agora.data])

  const hora = Number(agora.hora.slice(0, 2))
  const resumo = resumirDia(agendamentos, `${agora.data}T${agora.hora}`)
  const agendamentosOrdenados = [...agendamentos].sort((a, b) =>
    a.inicio.localeCompare(b.inicio),
  )

  return (
    <section className="painel-dia">
      <header className="painel-cabecalho">
        <div>
          <span className="eyebrow eyebrow-dark">Painel do dia</span>
          <h1>{saudacaoPorHora(hora)}!</h1>
          <p className="painel-data">{formatarDataPainel(agora.data)}</p>
        </div>
        <div className="painel-atalhos">
          <button className="button button-primary" type="button" onClick={onNovoAgendamento}>
            Novo agendamento
          </button>
          <button className="button button-secondary" type="button" onClick={onAbrirAgenda}>
            Agenda
          </button>
          <button className="button button-secondary" type="button" onClick={onAbrirSemana}>
            Semana
          </button>
        </div>
      </header>

      <ErroBanner mensagem={erro} />

      <div className="painel-resumo">
        <article className="painel-card painel-card-destaque">
          <span className="painel-card-rotulo">Agendamentos ativos hoje</span>
          <strong>{carregando || erro ? '—' : resumo.totalAtivos}</strong>
        </article>
        <article className="painel-card">
          <span className="painel-card-rotulo">Receita prevista</span>
          <strong>
            {carregando || erro ? '—' : FORMATADOR_MOEDA.format(resumo.receitaPrevista)}
          </strong>
        </article>
        <article className="painel-card">
          <span className="painel-card-rotulo">Próximo cliente</span>
          {carregando || erro ? (
            <p className="painel-card-vazio">
              {carregando ? 'Carregando agenda...' : 'Indisponível no momento.'}
            </p>
          ) : resumo.proximoCliente ? (
            <>
              <strong className="painel-card-cliente">
                {resumo.proximoCliente.clienteNome}
              </strong>
              <p className="painel-card-detalhe">
                {formatarHora(resumo.proximoCliente.inicio)} ·{' '}
                {resumo.proximoCliente.servicoNome}
              </p>
            </>
          ) : (
            <p className="painel-card-vazio">Nenhum cliente agendado após agora.</p>
          )}
        </article>
      </div>

      <section className="painel-secao">
        <div className="painel-secao-cabecalho">
          <h2>Agendamentos de hoje</h2>
          {!carregando && !erro && (
            <span className="painel-contagem">
              {resumo.totalAtivos} {resumo.totalAtivos === 1 ? 'ativo' : 'ativos'}
            </span>
          )}
        </div>

        {carregando ? (
          <p className="empty-state">Carregando agendamentos de hoje...</p>
        ) : erro ? (
          <EstadoVazio
            variante="agenda"
            mensagem="Não foi possível carregar a agenda de hoje."
            dica="Verifique a conexão com o sistema e tente novamente."
          />
        ) : agendamentos.length === 0 ? (
          <EstadoVazio
            variante="agenda"
            mensagem="Nenhum agendamento para hoje."
            dica="Crie um novo agendamento ou consulte a agenda do dia."
            acao={
              <button className="button button-primary" type="button" onClick={onNovoAgendamento}>
                Novo agendamento
              </button>
            }
          />
        ) : (
          <div className="painel-agenda">
            {agendamentosOrdenados.map((agendamento) => {
              const cancelado = agendamento.status === 'CANCELADO'
              return (
                <article
                  className={
                    cancelado
                      ? 'painel-agendamento painel-agendamento-cancelado'
                      : 'painel-agendamento'
                  }
                  key={agendamento.id}
                >
                  <div className="painel-agendamento-horario">
                    <strong>{formatarHora(agendamento.inicio)}</strong>
                    <span>{formatarHora(agendamento.fim)}</span>
                  </div>
                  <div className="painel-agendamento-info">
                    <p className="painel-agendamento-cliente">{agendamento.clienteNome}</p>
                    <p className="painel-agendamento-detalhe">
                      {agendamento.servicoNome} · {agendamento.profissionalNome}
                    </p>
                  </div>
                  <StatusBadge status={agendamento.status} />
                </article>
              )
            })}
          </div>
        )}
      </section>
    </section>
  )
}
