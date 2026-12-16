import { servicosApi, type Servico, type ServicoFormulario } from '../api/servicos'
import { CadastroForm } from '../components/CadastroForm'
import { CartaoCadastro } from '../components/CartaoCadastro'
import { ErroBanner } from '../components/ErroBanner'
import { EstadoVazio } from '../components/EstadoVazio'
import { FormField } from '../components/FormField'
import { useCadastro } from '../hooks/useCadastro'
import { iniciaisDoNome } from '../shared/iniciais'

const FORMULARIO_VAZIO: ServicoFormulario = {
  nome: '',
  duracaoMinutos: '',
  preco: '',
}

const paraFormulario = (servico: Servico): ServicoFormulario => ({
  nome: servico.nome,
  duracaoMinutos: String(servico.duracaoMinutos),
  preco: String(servico.preco),
})

const rotuloItem = (servico: Servico) => servico.nome

function formatarDuracao(minutos: number): string {
  return `${minutos} min`
}

function formatarPreco(valor: number): string {
  return valor.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

export function ServicosPage() {
  const cadastro = useCadastro({
    api: servicosApi,
    formularioInicial: FORMULARIO_VAZIO,
    paraFormulario,
    rotuloItem,
  })

  return (
    <section className="cadastro-page">
      <header className="page-header">
        <div>
          <span className="eyebrow eyebrow-dark">Cadastros base</span>
          <h1>Serviços</h1>
          <p>
            Defina nome, duração e preço dos serviços oferecidos. A duração será usada pelo
            motor de agendamento nas próximas fatias.
          </p>
        </div>
      </header>

      <ErroBanner mensagem={cadastro.erro} />

      <div className="cadastro-grid">
        <CadastroForm
          titulo="serviço"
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
            placeholder="Ex.: Corte feminino"
          />
          <FormField
            label="Duração (minutos)"
            name="duracaoMinutos"
            type="number"
            min="1"
            step="1"
            value={cadastro.formulario.duracaoMinutos}
            onChange={(valor) => cadastro.setCampo('duracaoMinutos', valor)}
            error={cadastro.errosCampo.duracaoMinutos}
            required
            placeholder="60"
          />
          <FormField
            label="Preço (R$)"
            name="preco"
            type="number"
            min="0"
            step="0.01"
            value={cadastro.formulario.preco}
            onChange={(valor) => cadastro.setCampo('preco', valor)}
            error={cadastro.errosCampo.preco}
            required
            placeholder="120.00"
          />
        </CadastroForm>

        <div className="cadastro-list">
          <h2>Serviços cadastrados</h2>
          {cadastro.carregando ? (
            <p className="empty-state">Carregando...</p>
          ) : cadastro.itens.length === 0 ? (
            <EstadoVazio
              variante="servicos"
              mensagem="Nenhum serviço cadastrado ainda."
              dica="Cadastre o primeiro serviço com nome, duração e preço no formulário."
            />
          ) : (
            <div className="cadastro-cards">
              {cadastro.itens.map((servico) => (
                <CartaoCadastro
                  key={servico.id}
                  avatar={iniciaisDoNome(servico.nome)}
                  avatarSuave
                  titulo={servico.nome}
                  subtitulo={`${formatarDuracao(servico.duracaoMinutos)} · ${formatarPreco(servico.preco)}`}
                  acoes={
                    <>
                      <button
                        className="button button-secondary button-small"
                        type="button"
                        onClick={() => cadastro.iniciarEdicao(servico)}
                      >
                        Editar
                      </button>
                      <button
                        className="button button-danger button-small"
                        type="button"
                        onClick={() => cadastro.excluir(servico)}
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
