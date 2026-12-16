import { useEffect, useState } from 'react'
import { criarApiHorariosTrabalho } from '../api/horariosTrabalho'
import {
  profissionaisApi,
  type Profissional,
  type ProfissionalFormulario,
} from '../api/profissionais'
import { CadastroForm } from '../components/CadastroForm'
import { CartaoCadastro } from '../components/CartaoCadastro'
import { ErroBanner } from '../components/ErroBanner'
import { EstadoVazio } from '../components/EstadoVazio'
import { FormField } from '../components/FormField'
import { useCadastro } from '../hooks/useCadastro'
import { corDoProfissional } from '../shared/cores'
import { resumirExpediente } from '../shared/expediente'
import { iniciaisDoNome } from '../shared/iniciais'
import { ProfissionalExpedientePage } from './ProfissionalExpedientePage'

const FORMULARIO_VAZIO: ProfissionalFormulario = {
  nome: '',
  telefone: '',
  especialidade: '',
}

const paraFormulario = (profissional: Profissional): ProfissionalFormulario => ({
  nome: profissional.nome,
  telefone: profissional.telefone,
  especialidade: profissional.especialidade ?? '',
})

const rotuloItem = (profissional: Profissional) => profissional.nome

const EXPEDIENTE_INDISPONIVEL = 'Expediente indisponível'
const EXPEDIENTE_CARREGANDO = 'Carregando expediente...'

export function ProfissionaisPage() {
  const [profissionalEmExpediente, setProfissionalEmExpediente] = useState<Profissional | null>(null)
  const [expedientes, setExpedientes] = useState<Record<number, string>>({})
  const cadastro = useCadastro({
    api: profissionaisApi,
    formularioInicial: FORMULARIO_VAZIO,
    paraFormulario,
    rotuloItem,
  })

  useEffect(() => {
    let ativo = true
    const ids = cadastro.itens.map((profissional) => profissional.id)
    setExpedientes({})
    if (ids.length === 0) {
      return
    }

    Promise.all(
      ids.map(async (id) => {
        try {
          const horarios = await criarApiHorariosTrabalho(id).listar()
          return [id, resumirExpediente(horarios)] as const
        } catch {
          return [id, EXPEDIENTE_INDISPONIVEL] as const
        }
      }),
    ).then((entradas) => {
      if (!ativo) {
        return
      }
      const mapa: Record<number, string> = {}
      for (const [id, resumo] of entradas) {
        mapa[id] = resumo
      }
      setExpedientes(mapa)
    })

    return () => {
      ativo = false
    }
  }, [cadastro.itens])

  if (profissionalEmExpediente) {
    return (
      <ProfissionalExpedientePage
        profissional={profissionalEmExpediente}
        onVoltar={() => setProfissionalEmExpediente(null)}
      />
    )
  }

  return (
    <section className="cadastro-page">
      <header className="page-header">
        <div>
          <span className="eyebrow eyebrow-dark">Cadastros base</span>
          <h1>Profissionais</h1>
          <p>
            Cadastre quem atende no estabelecimento. Na v1, todo profissional pode realizar
            qualquer serviço.
          </p>
        </div>
      </header>

      <ErroBanner mensagem={cadastro.erro} />

      <div className="cadastro-grid">
        <CadastroForm
          titulo="profissional"
          editando={cadastro.editandoId !== null}
          salvando={cadastro.salvando}
          onSalvar={cadastro.salvar}
          onCancelar={cadastro.cancelarEdicao}
        >
          <FormField
            label="Nome"
            name="nome"
            value={cadastro.formulario.nome}
            onChange={(valor) => cadastro.setCampo('nome', valor)}
            error={cadastro.errosCampo.nome}
            required
            placeholder="Ex.: Ana Souza"
          />
          <FormField
            label="Telefone"
            name="telefone"
            value={cadastro.formulario.telefone}
            onChange={(valor) => cadastro.setCampo('telefone', valor)}
            error={cadastro.errosCampo.telefone}
            required
            placeholder="(11) 99999-0000"
          />
          <FormField
            label="Especialidade"
            name="especialidade"
            value={cadastro.formulario.especialidade}
            onChange={(valor) => cadastro.setCampo('especialidade', valor)}
            error={cadastro.errosCampo.especialidade}
            placeholder="Ex.: Cabeleireira"
          />
        </CadastroForm>

        <div className="cadastro-list">
          <h2>Profissionais cadastrados</h2>
          {cadastro.carregando ? (
            <p className="empty-state">Carregando...</p>
          ) : cadastro.itens.length === 0 ? (
            <EstadoVazio
              variante="profissionais"
              mensagem="Nenhum profissional cadastrado ainda."
              dica="Use o formulário para adicionar o primeiro profissional."
            />
          ) : (
            <div className="cadastro-cards">
              {cadastro.itens.map((profissional) => (
                <CartaoCadastro
                  key={profissional.id}
                  avatar={iniciaisDoNome(profissional.nome)}
                  corAvatar={corDoProfissional(profissional.id)}
                  titulo={profissional.nome}
                  subtitulo={profissional.especialidade ?? 'Especialidade não informada'}
                  detalhes={
                    <>
                      <p className="cadastro-card-dado">
                        <span>Telefone</span>
                        {profissional.telefone}
                      </p>
                      <p className="cadastro-card-dado">
                        <span>Expediente</span>
                        {expedientes[profissional.id] ?? EXPEDIENTE_CARREGANDO}
                      </p>
                    </>
                  }
                  acoes={
                    <>
                      <button
                        className="button button-secondary button-small"
                        type="button"
                        onClick={() => setProfissionalEmExpediente(profissional)}
                      >
                        Expediente
                      </button>
                      <button
                        className="button button-secondary button-small"
                        type="button"
                        onClick={() => cadastro.iniciarEdicao(profissional)}
                      >
                        Editar
                      </button>
                      <button
                        className="button button-danger button-small"
                        type="button"
                        onClick={() => cadastro.excluir(profissional)}
                      >
                        Excluir
                      </button>
                    </>
                  }
                />
              ))}
            </div>
          )}
        </div>
      </div>
    </section>
  )
}
