import { useMemo } from 'react'
import {
  criarApiBloqueios,
  type Bloqueio,
  type BloqueioFormulario,
} from '../api/bloqueios'
import {
  criarApiHorariosTrabalho,
  type HorarioTrabalho,
  type HorarioTrabalhoFormulario,
} from '../api/horariosTrabalho'
import type { Profissional } from '../api/profissionais'
import { CadastroForm } from '../components/CadastroForm'
import { CadastroTable, type ColunaTabela } from '../components/CadastroTable'
import { ErroBanner } from '../components/ErroBanner'
import { FormField } from '../components/FormField'
import { useCadastro } from '../hooks/useCadastro'

const DIAS_SEMANA = [
  { valor: '1', rotulo: 'Segunda-feira' },
  { valor: '2', rotulo: 'Terça-feira' },
  { valor: '3', rotulo: 'Quarta-feira' },
  { valor: '4', rotulo: 'Quinta-feira' },
  { valor: '5', rotulo: 'Sexta-feira' },
  { valor: '6', rotulo: 'Sábado' },
  { valor: '7', rotulo: 'Domingo' },
]

const HORARIO_VAZIO: HorarioTrabalhoFormulario = {
  diaSemana: '1',
  horaInicio: '',
  horaFim: '',
}

const BLOQUEIO_VAZIO: BloqueioFormulario = {
  inicio: '',
  fim: '',
  motivo: '',
}

const rotuloDia = (diaSemana: number) =>
  DIAS_SEMANA.find((dia) => Number(dia.valor) === diaSemana)?.rotulo ?? String(diaSemana)

const horarioParaFormulario = (horario: HorarioTrabalho): HorarioTrabalhoFormulario => ({
  diaSemana: String(horario.diaSemana),
  horaInicio: horario.horaInicio,
  horaFim: horario.horaFim,
})

const bloqueioParaFormulario = (bloqueio: Bloqueio): BloqueioFormulario => ({
  inicio: bloqueio.inicio.slice(0, 16),
  fim: bloqueio.fim.slice(0, 16),
  motivo: bloqueio.motivo,
})

const rotuloHorario = (horario: HorarioTrabalho) =>
  `${rotuloDia(horario.diaSemana)} ${horario.horaInicio}–${horario.horaFim}`

const rotuloBloqueio = (bloqueio: Bloqueio) => `${bloqueio.motivo} (${bloqueio.inicio})`

function formatarDataHora(valor: string): string {
  const [data, hora = ''] = valor.split('T')
  const partes = data.split('-')
  if (partes.length !== 3) {
    return valor
  }
  const [ano, mes, dia] = partes
  return `${dia}/${mes}/${ano} ${hora.slice(0, 5)}`
}

const colunasHorario: ColunaTabela<HorarioTrabalho>[] = [
  { chave: 'dia', titulo: 'Dia', render: (horario) => rotuloDia(horario.diaSemana) },
  { chave: 'inicio', titulo: 'Início', render: (horario) => horario.horaInicio },
  { chave: 'fim', titulo: 'Fim', render: (horario) => horario.horaFim },
]

const colunasBloqueio: ColunaTabela<Bloqueio>[] = [
  { chave: 'inicio', titulo: 'Início', render: (bloqueio) => formatarDataHora(bloqueio.inicio) },
  { chave: 'fim', titulo: 'Fim', render: (bloqueio) => formatarDataHora(bloqueio.fim) },
  { chave: 'motivo', titulo: 'Motivo', render: (bloqueio) => bloqueio.motivo },
]

type ProfissionalExpedientePageProps = {
  profissional: Profissional
  onVoltar: () => void
}

export function ProfissionalExpedientePage({
  profissional,
  onVoltar,
}: ProfissionalExpedientePageProps) {
  const apiHorarios = useMemo(
    () => criarApiHorariosTrabalho(profissional.id),
    [profissional.id],
  )
  const apiBloqueios = useMemo(
    () => criarApiBloqueios(profissional.id),
    [profissional.id],
  )

  const horarios = useCadastro({
    api: apiHorarios,
    formularioInicial: HORARIO_VAZIO,
    paraFormulario: horarioParaFormulario,
    rotuloItem: rotuloHorario,
  })
  const bloqueios = useCadastro({
    api: apiBloqueios,
    formularioInicial: BLOQUEIO_VAZIO,
    paraFormulario: bloqueioParaFormulario,
    rotuloItem: rotuloBloqueio,
  })

  return (
    <section className="cadastro-page">
      <header className="page-header">
        <div>
          <span className="eyebrow eyebrow-dark">Expediente e bloqueios</span>
          <h1>{profissional.nome}</h1>
          <p>
            Defina os turnos semanais de atendimento e os bloqueios pontuais deste profissional.
          </p>
        </div>
        <button className="button button-ghost" type="button" onClick={onVoltar}>
          Voltar aos profissionais
        </button>
      </header>

      <div className="expediente-section">
        <ErroBanner mensagem={horarios.erro} />
        <div className="cadastro-grid">
          <CadastroForm
            titulo="horário"
            editando={horarios.editandoId !== null}
            salvando={horarios.salvando}
            onSalvar={horarios.salvar}
            onCancelar={horarios.cancelarEdicao}
          >
            <FormField
              label="Dia da semana"
              name="diaSemana"
              type="select"
              options={DIAS_SEMANA}
              value={horarios.formulario.diaSemana}
              onChange={(valor) => horarios.setCampo('diaSemana', valor)}
              error={horarios.errosCampo.diaSemana}
              required
            />
            <FormField
              label="Hora de início"
              name="horaInicio"
              type="time"
              value={horarios.formulario.horaInicio}
              onChange={(valor) => horarios.setCampo('horaInicio', valor)}
              error={horarios.errosCampo.horaInicio}
              required
            />
            <FormField
              label="Hora de fim"
              name="horaFim"
              type="time"
              value={horarios.formulario.horaFim}
              onChange={(valor) => horarios.setCampo('horaFim', valor)}
              error={horarios.errosCampo.horaFim}
              required
            />
          </CadastroForm>

          <div className="cadastro-list">
            <h2>Horários de trabalho</h2>
            <CadastroTable
              itens={horarios.itens}
              colunas={colunasHorario}
              carregando={horarios.carregando}
              mensagemVazia="Nenhum horário de trabalho cadastrado ainda."
              onEditar={horarios.iniciarEdicao}
              onExcluir={horarios.excluir}
            />
          </div>
        </div>
      </div>

      <div className="expediente-section">
        <ErroBanner mensagem={bloqueios.erro} />
        <div className="cadastro-grid">
          <CadastroForm
            titulo="bloqueio"
            editando={bloqueios.editandoId !== null}
            salvando={bloqueios.salvando}
            onSalvar={bloqueios.salvar}
            onCancelar={bloqueios.cancelarEdicao}
          >
            <FormField
              label="Início"
              name="inicio"
              type="datetime-local"
              value={bloqueios.formulario.inicio}
              onChange={(valor) => bloqueios.setCampo('inicio', valor)}
              error={bloqueios.errosCampo.inicio}
              required
            />
            <FormField
              label="Fim"
              name="fim"
              type="datetime-local"
              value={bloqueios.formulario.fim}
              onChange={(valor) => bloqueios.setCampo('fim', valor)}
              error={bloqueios.errosCampo.fim}
              required
            />
            <FormField
              label="Motivo"
              name="motivo"
              value={bloqueios.formulario.motivo}
              onChange={(valor) => bloqueios.setCampo('motivo', valor)}
              error={bloqueios.errosCampo.motivo}
              required
              placeholder="Ex.: Férias, atestado ou pausa extraordinária"
            />
          </CadastroForm>

          <div className="cadastro-list">
            <h2>Bloqueios</h2>
            <CadastroTable
              itens={bloqueios.itens}
              colunas={colunasBloqueio}
              carregando={bloqueios.carregando}
              mensagemVazia="Nenhum bloqueio cadastrado ainda."
              onEditar={bloqueios.iniciarEdicao}
              onExcluir={bloqueios.excluir}
            />
          </div>
        </div>
      </div>
    </section>
  )
}
