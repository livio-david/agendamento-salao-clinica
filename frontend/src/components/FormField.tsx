import type { ChangeEvent } from 'react'

export type OpcaoCampo = {
  valor: string
  rotulo: string
}

type FormFieldProps = {
  label: string
  name: string
  value: string
  onChange: (valor: string) => void
  error?: string
  type?: 'text' | 'email' | 'number' | 'textarea' | 'select' | 'time' | 'date' | 'datetime-local'
  options?: OpcaoCampo[]
  required?: boolean
  autoFocus?: boolean
  placeholder?: string
  step?: string
  min?: string
}

export function FormField({
  label,
  name,
  value,
  onChange,
  error,
  type = 'text',
  options,
  required,
  autoFocus,
  placeholder,
  step,
  min,
}: FormFieldProps) {
  const id = `campo-${name}`
  const propsComuns = {
    id,
    name,
    value,
    required,
    autoFocus,
    'aria-invalid': error ? true : undefined,
    'aria-describedby': error ? `${id}-erro` : undefined,
  }
  const aoAlterar = (
    evento: ChangeEvent<HTMLInputElement | HTMLTextAreaElement | HTMLSelectElement>,
  ) => onChange(evento.target.value)

  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      {type === 'textarea' ? (
        <textarea {...propsComuns} placeholder={placeholder} onChange={aoAlterar} rows={3} />
      ) : type === 'select' ? (
        <select {...propsComuns} onChange={aoAlterar}>
          {(options ?? []).map((opcao) => (
            <option key={opcao.valor} value={opcao.valor}>
              {opcao.rotulo}
            </option>
          ))}
        </select>
      ) : (
        <input
          {...propsComuns}
          type={type}
          step={step}
          min={min}
          placeholder={placeholder}
          onChange={aoAlterar}
        />
      )}
      {error && (
        <span className="field-error" id={`${id}-erro`}>
          {error}
        </span>
      )}
    </div>
  )
}
