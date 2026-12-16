import type { ChangeEvent } from 'react'

type FormFieldProps = {
  label: string
  name: string
  value: string
  onChange: (valor: string) => void
  error?: string
  type?: 'text' | 'email' | 'number' | 'textarea'
  required?: boolean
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
  required,
  placeholder,
  step,
  min,
}: FormFieldProps) {
  const id = `campo-${name}`
  const props = {
    id,
    name,
    value,
    required,
    placeholder,
    'aria-invalid': error ? true : undefined,
    'aria-describedby': error ? `${id}-erro` : undefined,
    onChange: (evento: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
      onChange(evento.target.value),
  }

  return (
    <div className="field">
      <label htmlFor={id}>{label}</label>
      {type === 'textarea' ? (
        <textarea {...props} rows={3} />
      ) : (
        <input {...props} type={type} step={step} min={min} />
      )}
      {error && (
        <span className="field-error" id={`${id}-erro`}>
          {error}
        </span>
      )}
    </div>
  )
}
