import { fakeConfig } from '../../../test/unit-helpers';
import {
  CrisisFallback,
  PendingCrisisFallback,
} from '../triage/crisis-fallback';
import { ChatModule } from './chat.module';

// El schema de entorno hoy solo admite `none`; el config falso simula el
// día en que se agregue un proveedor real.
const moduleWith = (provider: string, fallback: CrisisFallback) =>
  new ChatModule(fakeConfig({ LLM_PROVIDER: provider }), fallback);

describe('ChatModule (protección de arranque)', () => {
  it('arranca con LLM_PROVIDER=none aunque el respaldo sea el marcador', () => {
    expect(() =>
      moduleWith('none', new PendingCrisisFallback()).onModuleInit(),
    ).not.toThrow();
  });

  it('no arranca con un proveedor real y el respaldo pendiente', () => {
    expect(() =>
      moduleWith('openai', new PendingCrisisFallback()).onModuleInit(),
    ).toThrow(/LLM_PROVIDER=openai.*léxico de SafetyGate \(issue #30\)/s);
  });

  it('arranca con un proveedor real cuando el respaldo ya no es el marcador', () => {
    expect(() =>
      moduleWith('openai', { detect: () => 0 }).onModuleInit(),
    ).not.toThrow();
  });
});
