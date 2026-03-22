export interface DemoCard {
  id: string;
  label: string;
  description: string;
  tone: 'default' | 'alert';
  toneLabel: string;
}

export const DEMO_CARDS: DemoCard[] = [
  {
    id: 'aaaaaaaa-1111-1111-1111-111111111111',
    label: 'Active card',
    description: 'Use for successful debit and credit authorizations.',
    tone: 'default',
    toneLabel: 'Ready'
  },
  {
    id: 'bbbbbbbb-2222-2222-2222-222222222222',
    label: 'Inactive card',
    description: 'Useful to validate decline handling and error responses.',
    tone: 'alert',
    toneLabel: 'Decline'
  },
  {
    id: 'cccccccc-3333-3333-3333-333333333333',
    label: 'Low-limit card',
    description: 'Useful to validate insufficient limit scenarios.',
    tone: 'alert',
    toneLabel: 'Limit'
  }
];

