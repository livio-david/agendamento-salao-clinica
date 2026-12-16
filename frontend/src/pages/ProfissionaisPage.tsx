import { useState } from 'react'
import {
  profissionaisApi,
  type Profissional,
  type ProfissionalFormulario,
} from '../api/profissionais'
import { CadastroForm } from '../components/CadastroForm'
import { CadastroTable, type ColunaTabela } from '../components/CadastroTable'
import { ErroBanner } from '../components/ErroBanner'
import { FormField } from '../components/FormField'
import { useCadastro } from '../hooks/useCadastro'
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

const colunas: ColunaTabela<Profissional>[] = [
  { chave: 'nome', titulo: 'Nome', render: (profissional) => profissional.nome },
  { chave: 'telefone', titulo: 'Telefone', render: (profissional) => profissional.telefone },
  {
    chave: 'especialidade',
    titulo: 'Especialidade',
    render: (profissional) => profissional.especialidade ?? '—',
  },
]

export function ProfissionaisPage() {
  const [profissionalEmExpediente, setProfissionalEmExpediente] = useState<Profissional | null>(null)
  const cadastro = useCadastro({
    api: profissionaisApi,
    formularioInicial: FORMULARIO_VAZIO,
    paraFormulario,
    rotuloItem,
  })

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
          <CadastroTable
            itens={cadastro.itens}
            colunas={colunas}
            carregando={cadastro.carregando}
            mensagemVazia="Nenhum profissional cadastrado ainda. Use o formulário para adicionar o primeiro."
            onEditar={cadastro.iniciarEdicao}
            onExcluir={cadastro.excluir}
            acoesExtras={[
              { rotulo: 'Expediente', onAcionar: setProfissionalEmExpediente },
            ]}
          />
        </div>
      </div>
    </section>
  )
}
