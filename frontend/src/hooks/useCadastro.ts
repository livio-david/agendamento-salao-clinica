import { useCallback, useEffect, useState, type FormEvent } from 'react'
import { ApiError } from '../api/http'

export type CadastroApi<T, I> = {
  listar: () => Promise<T[]>
  criar: (formulario: I) => Promise<T>
  atualizar: (id: number, formulario: I) => Promise<T>
  excluir: (id: number) => Promise<void>
}

type Parametros<T extends { id: number }, I> = {
  api: CadastroApi<T, I>
  formularioInicial: I
  paraFormulario: (item: T) => I
  rotuloItem: (item: T) => string
}

function mensagemDoErro(erro: unknown): string {
  if (erro instanceof ApiError) {
    return erro.payload.mensagem ?? 'Não foi possível concluir a operação.'
  }
  return 'Não foi possível conectar à API.'
}

export function useCadastro<T extends { id: number }, I>({
  api,
  formularioInicial,
  paraFormulario,
  rotuloItem,
}: Parametros<T, I>) {
  const [itens, setItens] = useState<T[]>([])
  const [carregando, setCarregando] = useState(true)
  const [salvando, setSalvando] = useState(false)
  const [erro, setErro] = useState<string | null>(null)
  const [errosCampo, setErrosCampo] = useState<Record<string, string>>({})
  const [formulario, setFormulario] = useState<I>(formularioInicial)
  const [editandoId, setEditandoId] = useState<number | null>(null)

  const carregar = useCallback(async () => {
    setCarregando(true)
    try {
      setItens(await api.listar())
      setErro(null)
    } catch (excecao) {
      setErro(mensagemDoErro(excecao))
    } finally {
      setCarregando(false)
    }
  }, [api])

  useEffect(() => {
    void carregar()
  }, [carregar])

  function limparFormulario() {
    setFormulario(formularioInicial)
    setEditandoId(null)
    setErrosCampo({})
  }

  function setCampo<K extends keyof I>(campo: K, valor: I[K]) {
    setFormulario((atual) => ({ ...atual, [campo]: valor }))
    setErrosCampo((atuais) => {
      const chave = String(campo)
      if (!(chave in atuais)) {
        return atuais
      }
      const proximos = { ...atuais }
      delete proximos[chave]
      return proximos
    })
  }

  function iniciarEdicao(item: T) {
    setFormulario(paraFormulario(item))
    setEditandoId(item.id)
    setErrosCampo({})
    setErro(null)
  }

  function cancelarEdicao() {
    limparFormulario()
    setErro(null)
  }

  function aplicarErro(excecao: unknown) {
    setErro(mensagemDoErro(excecao))
    setErrosCampo(excecao instanceof ApiError ? (excecao.payload.erros ?? {}) : {})
  }

  async function salvar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setSalvando(true)
    setErro(null)
    setErrosCampo({})
    try {
      if (editandoId === null) {
        await api.criar(formulario)
      } else {
        await api.atualizar(editandoId, formulario)
      }
      limparFormulario()
      await carregar()
    } catch (excecao) {
      aplicarErro(excecao)
    } finally {
      setSalvando(false)
    }
  }

  async function excluir(item: T) {
    if (!window.confirm(`Excluir "${rotuloItem(item)}"?`)) {
      return
    }
    setErro(null)
    try {
      await api.excluir(item.id)
      if (editandoId === item.id) {
        limparFormulario()
      }
      await carregar()
    } catch (excecao) {
      setErro(mensagemDoErro(excecao))
    }
  }

  return {
    itens,
    carregando,
    salvando,
    erro,
    errosCampo,
    formulario,
    editandoId,
    setCampo,
    iniciarEdicao,
    cancelarEdicao,
    salvar,
    excluir,
  }
}
