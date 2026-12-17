type Plano = {
  nome: string
  preco: string
  resumo: string
  itens: string[]
  destaque?: boolean
}

const PLANOS: Plano[] = [
  {
    nome: 'Essencial',
    preco: 'R$ 39,90',
    resumo: 'Para quem atende sozinho.',
    itens: [
      '1 profissional',
      'Agenda semanal e painel do dia',
      'Lembrete de WhatsApp',
      'Acesso protegido',
    ],
  },
  {
    nome: 'Profissional',
    preco: 'R$ 79,90',
    resumo: 'Para salões com uma pequena equipe.',
    destaque: true,
    itens: [
      'Até 3 profissionais',
      'Tudo do Essencial',
      'Página pública e relatórios',
    ],
  },
  {
    nome: 'Studio',
    preco: 'R$ 129,90',
    resumo: 'Para equipes maiores.',
    itens: [
      'Profissionais ilimitados',
      'Tudo do Profissional',
      'Suporte prioritário',
    ],
  },
]

export function SecaoPlanos() {
  return (
    <section className="apresentacao-secao" id="planos" aria-labelledby="titulo-planos">
      <header className="apresentacao-secao-cabecalho">
        <span className="eyebrow">Planos</span>
        <h2 id="titulo-planos">Um plano para cada tamanho de agenda</h2>
        <p>
          Escolha pelo número de profissionais e pelos recursos que o seu estabelecimento precisa.
        </p>
      </header>

      <div className="apresentacao-planos">
        {PLANOS.map((plano) => (
          <article
            className={
              plano.destaque
                ? 'apresentacao-plano apresentacao-plano-destaque'
                : 'apresentacao-plano'
            }
            key={plano.nome}
          >
            {plano.destaque && <span className="apresentacao-plano-selo">Mais escolhido</span>}
            <h3>{plano.nome}</h3>
            <p className="apresentacao-plano-preco">
              <strong>{plano.preco}</strong>
              <span>/mês</span>
            </p>
            <p className="apresentacao-plano-resumo">{plano.resumo}</p>
            <ul className="apresentacao-plano-itens">
              {plano.itens.map((item) => (
                <li key={item}>{item}</li>
              ))}
            </ul>
          </article>
        ))}
      </div>
    </section>
  )
}
