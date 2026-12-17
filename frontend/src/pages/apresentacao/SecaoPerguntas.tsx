const PERGUNTAS = [
  {
    pergunta: 'Preciso instalar algum programa?',
    resposta:
      'Não. O Agenda Viva funciona no navegador do computador ou do celular, sem instalação.',
  },
  {
    pergunta: 'Funciona no celular?',
    resposta:
      'Sim. A agenda, os cadastros e o painel do dia se adaptam à tela do celular, com navegação por toque.',
  },
  {
    pergunta: 'Meus dados ficam seguros?',
    resposta:
      'O acesso ao painel é protegido por login com sessão em cookie HttpOnly, proteção CSRF e limite de tentativas.',
  },
  {
    pergunta: 'Posso cancelar quando quiser?',
    resposta: 'Sim. O cancelamento pode ser pedido quando você quiser.',
  },
  {
    pergunta: 'Como funciona o teste?',
    resposta:
      'Fale com a gente pelo WhatsApp para conhecer a demonstração e combinar o teste para o seu estabelecimento.',
  },
]

export function SecaoPerguntas() {
  return (
    <section
      className="apresentacao-secao"
      id="perguntas"
      aria-labelledby="titulo-perguntas"
    >
      <header className="apresentacao-secao-cabecalho">
        <span className="eyebrow">Perguntas</span>
        <h2 id="titulo-perguntas">Dúvidas frequentes</h2>
        <p>Respostas rápidas para decidir com tranquilidade.</p>
      </header>

      <div className="apresentacao-perguntas">
        {PERGUNTAS.map((item) => (
          <details className="apresentacao-pergunta" key={item.pergunta}>
            <summary>{item.pergunta}</summary>
            <p>{item.resposta}</p>
          </details>
        ))}
      </div>
    </section>
  )
}
