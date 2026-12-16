import { clientesApi, type Cliente, type ClienteFormulario } from '../api/clientes'
import { CadastroForm } from '../components/CadastroForm'
import { CartaoCadastro } from '../components/CartaoCadastro'
import { ErroBanner } from '../components/ErroBanner'
import { EstadoVazio } from '../components/EstadoVazio'
import { FormField } from '../components/FormField'
import { useCadastro } from '../hooks/useCadastro'
import { iniciaisDoNome } from '../shared/iniciais'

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
          {cadastro.carregando ? (
            <p className="empty-state">Carregando...</p>
          ) : cadastro.itens.length === 0 ? (
            <EstadoVazio
              variante="clientes"
              mensagem="Nenhum cliente cadastrado ainda."
              dica="Cadastre o primeiro cliente para usar nos agendamentos."
            />
          ) : (
            <div className="cadastro-cards">
              {cadastro.itens.map((cliente) => (
                <CartaoCadastro
                  key={cliente.id}
                  avatar={iniciaisDoNome(cliente.nome)}
                  avatarSuave
                  titulo={cliente.nome}
                  subtitulo={cliente.telefone}
                  detalhes={
                    <>
                      <p className="cadastro-card-dado">
                        <span>E-mail</span>
                        {cliente.email ?? '—'}
                      </p>
                      {cliente.observacoes && (
                        <p className="cadastro-card-dado">
                          <span>Observações</span>
                          {cliente.observacoes}
                        </p>
                      )}
                    </>
                  }
                  acoes={
                    <>
                      <button
                        className="button button-secondary button-small"
                        type="button"
                        onClick={() => cadastro.iniciarEdicao(cliente)}
                      >
                        Editar
                      </button>
                      <button
                        className="button button-danger button-small"
                        type="button"
                        onClick={() => cadastro.excluir(cliente)}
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
