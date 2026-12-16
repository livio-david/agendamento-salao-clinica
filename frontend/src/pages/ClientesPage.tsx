import { clientesApi, type Cliente, type ClienteFormulario } from '../api/clientes'
import { CadastroForm } from '../components/CadastroForm'
import { CadastroTable, type ColunaTabela } from '../components/CadastroTable'
import { ErroBanner } from '../components/ErroBanner'
import { FormField } from '../components/FormField'
import { useCadastro } from '../hooks/useCadastro'

const FORMULARIO_VAZIO: ClienteFormulario = {
  nome: '',
  telefone: '',
  email: '',
  observacoes: '',
}

const paraFormulario = (cliente: Cliente): ClienteFormulario => ({
  nome: cliente.nome,
  telefone: cliente.telefone,
  email: cliente.email ?? '',
  observacoes: cliente.observacoes ?? '',
})

const rotuloItem = (cliente: Cliente) => cliente.nome

const colunas: ColunaTabela<Cliente>[] = [
  { chave: 'nome', titulo: 'Nome', render: (cliente) => cliente.nome },
  { chave: 'telefone', titulo: 'Telefone', render: (cliente) => cliente.telefone },
  { chave: 'email', titulo: 'E-mail', render: (cliente) => cliente.email ?? '—' },
  {
    chave: 'observacoes',
    titulo: 'Observações',
    render: (cliente) => cliente.observacoes ?? '—',
  },
]

export function ClientesPage() {
  const cadastro = useCadastro({
    api: clientesApi,
    formularioInicial: FORMULARIO_VAZIO,
    paraFormulario,
    rotuloItem,
  })

  return (
    <section className="cadastro-page">
      <header className="page-header">
        <div>
          <span className="eyebrow eyebrow-dark">Cadastros base</span>
          <h1>Clientes</h1>
          <p>
            Registre os clientes atendidos. O telefone será usado para gerar o lembrete de
            WhatsApp na Fatia 06.
          </p>
        </div>
      </header>

      <ErroBanner mensagem={cadastro.erro} />

      <div className="cadastro-grid">
        <CadastroForm
          titulo="cliente"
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
            placeholder="Ex.: Maria Lima"
          />
          <FormField
            label="Telefone"
            name="telefone"
            value={cadastro.formulario.telefone}
            onChange={(valor) => cadastro.setCampo('telefone', valor)}
            error={cadastro.errosCampo.telefone}
            required
            placeholder="(11) 98888-1111"
          />
          <FormField
            label="E-mail"
            name="email"
            type="email"
            value={cadastro.formulario.email}
            onChange={(valor) => cadastro.setCampo('email', valor)}
            error={cadastro.errosCampo.email}
            placeholder="cliente@example.com"
          />
          <FormField
            label="Observações"
            name="observacoes"
            type="textarea"
            value={cadastro.formulario.observacoes}
            onChange={(valor) => cadastro.setCampo('observacoes', valor)}
            error={cadastro.errosCampo.observacoes}
            placeholder="Preferências de horário, alergias, etc."
          />
        </CadastroForm>

        <div className="cadastro-list">
          <h2>Clientes cadastrados</h2>
          <CadastroTable
            itens={cadastro.itens}
            colunas={colunas}
            carregando={cadastro.carregando}
            mensagemVazia="Nenhum cliente cadastrado ainda. Cadastre o primeiro cliente para usar nos agendamentos."
            onEditar={cadastro.iniciarEdicao}
            onExcluir={cadastro.excluir}
          />
        </div>
      </div>
    </section>
  )
}
