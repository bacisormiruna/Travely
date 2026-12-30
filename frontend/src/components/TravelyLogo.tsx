type TravelyLogoProps = {
  className?: string
  title?: string
}

export function TravelyLogo({ className = 'size-10', title }: TravelyLogoProps) {
  return (
    <svg
      aria-hidden={title ? undefined : true}
      className={className}
      fill="none"
      role={title ? 'img' : undefined}
      viewBox="0 0 48 48"
      xmlns="http://www.w3.org/2000/svg"
    >
      {title && <title>{title}</title>}
      <circle cx="21" cy="28" fill="#172014" r="15.25" stroke="#B7F24A" strokeWidth="2.5" />
      <path
        d="M6.2 28h29.6M21 12.8c-4.1 4.3-6.1 9.4-6.1 15.2 0 5.9 2 11 6.1 15.2M21 12.8c4.1 4.3 6.1 9.4 6.1 15.2 0 5.9-2 11-6.1 15.2M8.8 19.2c3.6 2 7.7 3 12.2 3 3.2 0 6.3-.5 9.1-1.6M9.1 37.1c3.5-1.8 7.5-2.7 11.9-2.7 4.3 0 8.2.9 11.7 2.6"
        stroke="#B7F24A"
        strokeLinecap="round"
        strokeWidth="1.35"
      />
      <path
        d="M28.7 12.7c1.6.5 3.2 1.3 4.6 2.3"
        stroke="#B7F24A"
        strokeLinecap="round"
        strokeWidth="1.35"
      />

      <g stroke="#090B0A" strokeLinecap="round" strokeLinejoin="round" strokeWidth="5.2">
        <path d="m32.8 7.7-1.5 4.2M31.4 11.7l-2.3 2.5-1.7.2M31.5 11.8l2.1 4.1.7 4.4M32.2 8.8l4.2 1.8M32.1 8.9l-3.8.9" />
      </g>
      <circle cx="34.1" cy="4.5" fill="#B7F24A" r="2.8" stroke="#090B0A" strokeWidth="1.5" />
      <g stroke="#B7F24A" strokeLinecap="round" strokeLinejoin="round" strokeWidth="2.75">
        <path d="m32.8 7.7-1.5 4.2M31.4 11.7l-2.3 2.5-1.7.2M31.5 11.8l2.1 4.1.7 4.4M32.2 8.8l4.2 1.8M32.1 8.9l-3.8.9" />
        <path d="m27.4 14.4 1.5.2M34.3 20.3l.9 1.5" />
      </g>
    </svg>
  )
}
