import { useEffect, useState } from 'react'
import { listarAgendamentosPeriodo, type Agendamento } from '../api/agendamentos'
import { mensagemDoErro } from '../api/http'
import { listarProfissionais, type Profissional } from '../api/profissionais'
import { ErroBanner } from '../components/ErroBanner'
import { EstadoVazio } from '../components/EstadoVazio'
import { FormField } from '../components/FormField'
import { SemanaGrade } from '../components/SemanaGrade'
import {
  adicionarDias,
  dataLocalHoje,
  diasDaSemana,
  formatarDiaMes,
  inicioDaSemana,
} from '../shared/dataHora'

type SemanaPageProps = {
  onAbrirDia: (data: string, profissionalId?: number) => void
}

const FORMATADOR_MOEDA = new Intl.NumberFormat('pt-BR', {
  style: 'currency',
  currency: 'BRL',
})

export function SemanaPage({ onAbrirDia }: SemanaPageProps) {
  const [profissionais, setProfissionais] = useState<Profissional[]>([])
  const [profissionalFiltro, setProfissionalFiltro] = useState('todos')
  const [dataReferencia, setDataReferencia] = useState(dataLocalHoje)
  const [agendamentos, setAgendamentos] = useState<Agendamento[]>([])
  const [carregando, setCarregando] = useState(true)
  const [erro, setErro] = useState<string | null>(null)

  const inicioSemana = inicioDaSemana(dataReferencia)
  const fimSemana = adicionarDias(inicioSemana, 6)
  const dias = diasDaSemana(dataReferencia)

  useEffect(() => {
    let ativo = true
    listarProfissionais()
      .then((lista) => {
        if (ativo) {
          setProfissionais(lista)
        }
      })
      .catch((excecao) => {
        if (ativo) {
          setErro(mensagemDoErro(excecao))
        }
      })
    return () => {
      ativo = false
    }
  }, [])

  useEffect(() => {
    let ativo = true
    const profissionalId =
      profissionalFiltro === 'todos' ? undefined : Number(profissionalFiltro)
    setCarregando(true)
    listarAgendamentosPeriodo(inicioSemana, fimSemana, profissionalId)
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
  }, [inicioSemana, fimSemana, profissionalFiltro])

  const ativos = agendamentos.filter((agendamento) => agendamento.status === 'AGENDADO')
  const receitaPrevista = ativos.reduce((total, agendamento) => total + agendamento.preco, 0)
  const opcoesProfissionais = [
    { valor: 'todos', rotulo: 'Todos' },
    ...profissionais.map((profissional) => ({
      valor: String(profissional.id),
      rotulo: profissional.nome,
    })),
  ]

  function abrirDia(data: string) {
    const profissionalId =
      profissionalFiltro === 'todos' ? undefined : Number(profissionalFiltro)
    onAbrirDia(data, profissionalId)
  }

  return (
    <section className="cadastro-page">
      <header className="page-header">
        <div>
          <span className="eyebrow eyebrow-dark">Agenda semanal</span>
          <h1>Semana</h1>
          <p>
            Visualize os agendamentos da semana por dia e profissional, acompanhe a receita prevista
            e abra a agenda diária de cada dia.
          </p>
        </div>
      </header>

      <ErroBanner mensagem={erro} />

      <div className="semana-resumo">
        <div className="semana-resumo-item">
          <span>Agendamentos ativos</span>
          <strong>{ativos.length}</strong>
        </div>
        <div className="semana-resumo-item">
          <span>Receita prevista</span>
          <strong>{FORMATADOR_MOEDA.format(receitaPrevista)}</strong>
        </div>
      </div>

      <div className="cadastro-form semana-filtros">
        <div className="semana-controles">
          <div className="semana-navegacao">
            <button
              className="button button-secondary button-small"
              type="button"
              onClick={() => setDataReferencia(adicionarDias(dataReferencia, -7))}
            >
              Semana anterior
            </button>
            <button
              className="button button-secondary button-small"
              type="button"
              onClick={() => setDataReferencia(dataLocalHoje())}
            >
              Essa semana
            </button>
            <button
              className="button button-secondary button-small"
              type="button"
              onClick={() => setDataReferencia(adicionarDias(dataReferencia, 7))}
            >
              Próxima semana
            </button>
          </div>
          <span className="semana-periodo">
            {formatarDiaMes(inicioSemana)} a {formatarDiaMes(fimSemana)}
          </span>
        </div>
        <div className="form-grid semana-filtro-grid">
          <FormField
            label="Profissional"
            name="profissionalSemana"
            type="select"
            options={opcoesProfissionais}
            value={profissionalFiltro}
            onChange={(valor) => {
              setProfissionalFiltro(valor)
              setErro(null)
            }}
          />
        </div>
      </div>

      {carregando ? (
        <p className="empty-state">Carregando agendamentos da semana...</p>
      ) : (
        <>
          {agendamentos.length === 0 && (
            <EstadoVazio
              variante="semana"
              mensagem="Nenhum agendamento nesta semana."
              dica="Navegue para outra semana, ajuste o profissional ou abra um dia para agendar."
            />
          )}
          <SemanaGrade dias={dias} agendamentos={agendamentos} onAbrirDia={abrirDia} />
        </>
      )}
    </section>
  )
}
