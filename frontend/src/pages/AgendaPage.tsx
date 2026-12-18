import { useCallback, useEffect, useRef, useState, type FormEvent } from 'react'
import {
  cancelarAgendamento,
  criarAgendamento,
  listarAgendamentos,
  type Agendamento,
} from '../api/agendamentos'
import { listarClientes, type Cliente } from '../api/clientes'
import { ApiError, mensagemDoErro } from '../api/http'
import { listarProfissionais, type Profissional } from '../api/profissionais'
import { listarServicos, type Servico } from '../api/servicos'
import { AgendaTable } from '../components/AgendaTable'
import { CadastroForm } from '../components/CadastroForm'
import { ErroBanner } from '../components/ErroBanner'
import { FormField } from '../components/FormField'
import { dataLocalHoje } from '../shared/dataHora'

type CamposAgendamento = { servicoId: string; clienteId: string; inicio: string }

const FORMULARIO_VAZIO: CamposAgendamento = { servicoId: '', clienteId: '', inicio: '' }

type ItemComNome = { id: number; nome: string }

function montarOpcoes(itens: ItemComNome[], rotuloVazio: string) {
  const vazio = [{ valor: '', rotulo: rotuloVazio }]
  return [...vazio, ...itens.map((item) => ({ valor: String(item.id), rotulo: item.nome }))]
}

export type FocoAgenda = 'formulario' | 'lista'
export const ID_LISTA_AGENDA = 'agenda-lista'

type AgendaPageProps = {
  contextoInicial?: { data: string; profissionalId: string | null; foco?: FocoAgenda }
}

export function AgendaPage({ contextoInicial }: AgendaPageProps) {
  const listaRef = useRef<HTMLDivElement>(null)
  const [profissionais, setProfissionais] = useState<Profissional[]>([])
  const [servicos, setServicos] = useState<Servico[]>([])
  const [clientes, setClientes] = useState<Cliente[]>([])
  const [carregandoOpcoes, setCarregandoOpcoes] = useState(true)

  const [profissionalId, setProfissionalId] = useState(() => contextoInicial?.profissionalId ?? '')
  const [data, setData] = useState(() => contextoInicial?.data ?? dataLocalHoje())
  const [agendamentos, setAgendamentos] = useState<Agendamento[]>([])
  const [carregandoAgendamentos, setCarregandoAgendamentos] = useState(false)
  const [cancelandoId, setCancelandoId] = useState<number | null>(null)

  const [formulario, setFormulario] = useState<CamposAgendamento>(FORMULARIO_VAZIO)
  const [errosCampo, setErrosCampo] = useState<Record<string, string>>({})
  const [salvando, setSalvando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)

  useEffect(() => {
    let ativo = true

    Promise.all([listarProfissionais(), listarServicos(), listarClientes()])
      .then(([listaProfissionais, listaServicos, listaClientes]) => {
        if (!ativo) {
          return
        }
        setProfissionais(listaProfissionais)
        setServicos(listaServicos)
        setClientes(listaClientes)
        setProfissionalId((atual) =>
          listaProfissionais.some((profissional) => String(profissional.id) === atual)
            ? atual
            : (listaProfissionais[0] ? String(listaProfissionais[0].id) : ''),
        )
      })
      .catch((excecao) => {
        if (ativo) {
          setErro(mensagemDoErro(excecao))
        }
      })
      .finally(() => {
        if (ativo) {
          setCarregandoOpcoes(false)
        }
      })

    return () => {
      ativo = false
    }
  }, [])

  const carregarAgendamentos = useCallback(async () => {
    if (!profissionalId || !data) {
      setAgendamentos([])
      setCarregandoAgendamentos(false)
      return
    }

    setCarregandoAgendamentos(true)
    try {
      setAgendamentos(await listarAgendamentos(Number(profissionalId), data))
      setErro(null)
    } catch (excecao) {
      setErro(mensagemDoErro(excecao))
      setErrosCampo(excecao instanceof ApiError ? (excecao.payload.erros ?? {}) : {})
    } finally {
      setCarregandoAgendamentos(false)
    }
  }, [profissionalId, data])

  useEffect(() => {
    void carregarAgendamentos()
  }, [carregarAgendamentos])

  useEffect(() => {
    if (contextoInicial?.foco !== 'lista') {
      return
    }
    const lista = listaRef.current
    if (!lista) {
      return
    }
    lista.scrollIntoView({ block: 'start' })
    lista.focus({ preventScroll: true })
  }, [contextoInicial?.foco])

  const profissionalSelecionado = profissionais.find(
    (profissional) => String(profissional.id) === profissionalId,
  )

  const opcoesProfissionais = montarOpcoes(profissionais, 'Selecione um profissional')
  const opcoesServicos = montarOpcoes(servicos, 'Selecione um serviço')
  const opcoesClientes = montarOpcoes(clientes, 'Selecione um cliente')

  const dicaProfissional = profissionalSelecionado
    ? `O agendamento será criado para ${profissionalSelecionado.nome}.`
    : 'Selecione um profissional no filtro para criar um agendamento.'

  function setCampo(campo: keyof CamposAgendamento, valor: string) {
    setFormulario((atual) => ({ ...atual, [campo]: valor }))
    setErrosCampo((atuais) => {
      if (!(campo in atuais)) {
        return atuais
      }
      const proximos = { ...atuais }
      delete proximos[campo]
      return proximos
    })
  }

  function validarFormulario(): Record<string, string> {
    const erros: Record<string, string> = {}
    if (!profissionalId) {
      erros.profissionalId = 'Selecione um profissional.'
    }
    if (!formulario.servicoId) {
      erros.servicoId = 'Informe o serviço.'
    }
    if (!formulario.clienteId) {
      erros.clienteId = 'Informe o cliente.'
    }
    if (!formulario.inicio) {
      erros.inicio = 'Informe o início do agendamento.'
    }
    return erros
  }

  async function salvarAgendamento(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    const errosValidacao = validarFormulario()
    if (Object.keys(errosValidacao).length > 0) {
      setErrosCampo(errosValidacao)
      setErro('Dados inválidos.')
      return
    }

    setSalvando(true)
    setErro(null)
    setErrosCampo({})
    try {
      await criarAgendamento({
        profissionalId: Number(profissionalId),
        servicoId: Number(formulario.servicoId),
        clienteId: Number(formulario.clienteId),
        inicio: formulario.inicio,
      })
      setFormulario(FORMULARIO_VAZIO)
      await carregarAgendamentos()
    } catch (excecao) {
      setErro(mensagemDoErro(excecao))
      setErrosCampo(excecao instanceof ApiError ? (excecao.payload.erros ?? {}) : {})
    } finally {
      setSalvando(false)
    }
  }

  async function cancelar(id: number) {
    const agendamento = agendamentos.find((item) => item.id === id)
    if (!agendamento) {
      return
    }
    if (!window.confirm(`Cancelar o agendamento de ${agendamento.clienteNome}?`)) {
      return
    }

    setCancelandoId(id)
    setErro(null)
    try {
      await cancelarAgendamento(id)
      await carregarAgendamentos()
    } catch (excecao) {
      setErro(mensagemDoErro(excecao))
    } finally {
      setCancelandoId(null)
    }
  }

  return (
    <section className="cadastro-page">
      <header className="page-header">
        <div>
          <h1>Agenda</h1>
          <p>
            Selecione o profissional e o dia para consultar, criar e cancelar agendamentos sem
            sobreposição.
          </p>
        </div>
      </header>

      <ErroBanner mensagem={erro} />

      <div className="cadastro-form agenda-filtros">
        <h2>Filtro do dia</h2>
        <div className="form-grid agenda-filtros-grid">
          <FormField
            label="Profissional"
            name="profissionalId"
            type="select"
            options={opcoesProfissionais}
            value={profissionalId}
            onChange={(valor) => {
              setProfissionalId(valor)
              setErro(null)
            }}
            error={errosCampo.profissionalId}
            required
          />
          <FormField
            label="Data"
            name="data"
            type="date"
            value={data}
            onChange={(valor) => {
              setData(valor)
              setErro(null)
            }}
            error={errosCampo.data}
            required
          />
        </div>
        {carregandoOpcoes && <p className="empty-state empty-state-inline">Carregando opções...</p>}
      </div>

      <div className="cadastro-grid agenda-grid">
        <CadastroForm
          titulo="agendamento"
          editando={false}
          salvando={salvando}
          onSalvar={salvarAgendamento}
          onCancelar={() => setFormulario(FORMULARIO_VAZIO)}
        >
          <p className="form-hint">{dicaProfissional}</p>
          <FormField
            label="Serviço"
            name="servicoId"
            type="select"
            options={opcoesServicos}
            value={formulario.servicoId}
            onChange={(valor) => setCampo('servicoId', valor)}
            error={errosCampo.servicoId}
            required
            autoFocus={contextoInicial?.foco === 'formulario'}
          />
          <FormField
            label="Cliente"
            name="clienteId"
            type="select"
            options={opcoesClientes}
            value={formulario.clienteId}
            onChange={(valor) => setCampo('clienteId', valor)}
            error={errosCampo.clienteId}
            required
          />
          <FormField
            label="Início"
            name="inicio"
            type="datetime-local"
            value={formulario.inicio}
            onChange={(valor) => setCampo('inicio', valor)}
            error={errosCampo.inicio}
            required
          />
        </CadastroForm>

        <div
          className="cadastro-list agenda-lista"
          id={ID_LISTA_AGENDA}
          ref={listaRef}
          tabIndex={-1}
        >
          <h2>Agendamentos do dia</h2>
          <AgendaTable
            data={data}
            agendamentos={agendamentos}
            carregando={carregandoAgendamentos}
            cancelandoId={cancelandoId}
            onCancelar={cancelar}
          />
        </div>
      </div>
    </section>
  )
}
