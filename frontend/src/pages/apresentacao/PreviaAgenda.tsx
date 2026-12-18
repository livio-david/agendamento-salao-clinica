import type { CSSProperties } from 'react'
import { corDoProfissional } from '../../shared/cores'

type ItemPrevia = {
  horario: string
  cliente: string
  servico: string
  profissionalId: number
  cancelado?: boolean
}

type DiaPrevia = {
  dia: string
  itens: ItemPrevia[]
}

const PROFISSIONAIS = [
  { id: 1, nome: 'Ana' },
  { id: 2, nome: 'Bruno' },
  { id: 3, nome: 'Carla' },
]

const SEMANA: DiaPrevia[] = [
  {
    dia: 'Seg',
    itens: [
      { horario: '09:00', cliente: 'Maria', servico: 'Corte', profissionalId: 1 },
      { horario: '14:00', cliente: 'João', servico: 'Barba', profissionalId: 2 },
    ],
  },
  {
    dia: 'Ter',
    itens: [
      { horario: '10:00', cliente: 'Carla', servico: 'Escova', profissionalId: 3 },
      { horario: '16:00', cliente: 'Pedro', servico: 'Corte', profissionalId: 1 },
    ],
  },
  {
    dia: 'Qua',
    itens: [
      { horario: '11:00', cliente: 'Luiza', servico: 'Corte', profissionalId: 1, cancelado: true },
    ],
  },
  {
    dia: 'Qui',
    itens: [
      { horario: '08:30', cliente: 'Bruno', servico: 'Barba', profissionalId: 2 },
      { horario: '15:00', cliente: 'Sofia', servico: 'Escova', profissionalId: 3 },
    ],
  },
  {
    dia: 'Sex',
    itens: [
      { horario: '09:00', cliente: 'Marta', servico: 'Corte', profissionalId: 1 },
      { horario: '13:30', cliente: 'Rafael', servico: 'Barba', profissionalId: 2 },
    ],
  },
]

export function PreviaAgenda() {
  return (
    <figure className="apresentacao-previa">
      <div className="apresentacao-previa-topo">
        <p className="apresentacao-previa-titulo">Agenda da semana</p>
      </div>

      <div
        className="apresentacao-previa-visual"
        role="img"
        aria-label="Agenda semanal com horários coloridos por profissional e um agendamento cancelado riscado."
      >
        <div className="apresentacao-previa-cores">
          {PROFISSIONAIS.map((profissional) => (
            <span key={profissional.id}>
              <i
                style={{
                  background: corDoProfissional(profissional.id),
                }}
              />
              {profissional.nome}
            </span>
          ))}
        </div>

        <div className="apresentacao-previa-grade">
          {SEMANA.map((grupo) => (
            <div className="apresentacao-previa-dia" key={grupo.dia}>
              <span className="apresentacao-previa-dia-nome">{grupo.dia}</span>
              {grupo.itens.map((item) => (
                <div
                  className={
                    item.cancelado
                      ? 'apresentacao-previa-card apresentacao-previa-card-cancelado'
                      : 'apresentacao-previa-card'
                  }
                  key={`${grupo.dia}-${item.horario}`}
                  style={
                    {
                      '--cor-profissional': corDoProfissional(item.profissionalId),
                    } as CSSProperties
                  }
                >
                  <span className="apresentacao-previa-hora">{item.horario}</span>
                  <span className="apresentacao-previa-cliente">{item.cliente}</span>
                  <span className="apresentacao-previa-servico">{item.servico}</span>
                  {item.cancelado && (
                    <span className="apresentacao-previa-status">Cancelado</span>
                  )}
                </div>
              ))}
            </div>
          ))}
        </div>
      </div>

      <figcaption className="apresentacao-previa-caption">
        Prévia ilustrativa: exemplo de semana organizada por profissional, com cancelamento visível.
      </figcaption>
    </figure>
  )
}
