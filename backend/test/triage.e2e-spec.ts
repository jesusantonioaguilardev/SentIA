import { INestApplication } from '@nestjs/common';
import { JwtService } from '@nestjs/jwt';
import { Test } from '@nestjs/testing';
import request from 'supertest';
import { App } from 'supertest/types';
import { AppModule } from '../src/app.module';
import { configureApp } from '../src/app.setup';
import { PrismaService } from '../src/common/prisma/prisma.service';
import { ConsentService } from '../src/modules/consent/consent.service';
import { LLM_PROVIDER } from '../src/modules/triage/llm/llm-provider';

describe('POST /v1/triage (e2e)', () => {
  let app: INestApplication<App>;
  let token: string;
  const complete = jest.fn();
  const hasRequiredConsents = jest.fn();

  beforeAll(async () => {
    const moduleRef = await Test.createTestingModule({ imports: [AppModule] })
      .overrideProvider(PrismaService)
      .useValue({
        user: {
          findUnique: jest.fn().mockResolvedValue({
            status: 'active',
            tokensValidAfter: new Date(0),
          }),
        },
        $disconnect: jest.fn(),
      })
      .overrideProvider(ConsentService)
      .useValue({ hasRequiredConsents })
      .overrideProvider(LLM_PROVIDER)
      .useValue({ id: 'fake', complete })
      .compile();

    app = moduleRef.createNestApplication();
    configureApp(app);
    await app.init();
    token = await app
      .get(JwtService)
      .signAsync({ sub: 'u1', sid: 's1', role: 'user' });
  });

  afterAll(async () => {
    await app.close();
  });

  beforeEach(() => {
    complete.mockReset();
    hasRequiredConsents.mockResolvedValue(true);
  });

  const post = (body: unknown, auth = true) => {
    const req = request(app.getHttpServer()).post('/v1/triage');
    if (auth) req.set('Authorization', `Bearer ${token}`);
    return req.send(body as object);
  };

  it('devuelve el resultado del LLM', async () => {
    complete.mockResolvedValue({
      text: JSON.stringify({
        assessment: 'TOP_8',
        urgency: 1,
        transitionMessage: 'Gracias por contarlo.',
      }),
    });

    const res = await post({ message: 'Me he sentido cansado' }).expect(200);

    expect(res.body).toEqual({
      assessment: 'TOP_8',
      urgency: 1,
      transitionMessage: 'Gracias por contarlo.',
      source: 'llm',
    });
  });

  it('responde 200 neutro si el proveedor falla', async () => {
    complete.mockRejectedValue(new Error('caído'));

    const res = await post({ message: 'hola' }).expect(200);

    expect(res.body).toEqual({
      assessment: null,
      urgency: 0,
      transitionMessage: null,
      source: 'fallback',
    });
  });

  it('valida el cuerpo con el formato de error común', async () => {
    const res = await post({ message: '' }).expect(400);

    expect(res.body.error).toMatchObject({
      code: 'VALIDATION_ERROR',
      fields: ['message'],
    });
    expect(typeof res.body.error.traceId).toBe('string');
    expect(complete).not.toHaveBeenCalled();
  });

  it('exige sesión', async () => {
    const res = await post({ message: 'hola' }, false).expect(401);

    expect(res.body.error.code).toBe('UNAUTHORIZED');
  });

  it('exige consentimiento vigente', async () => {
    hasRequiredConsents.mockResolvedValue(false);

    const res = await post({ message: 'hola' }).expect(403);

    expect(res.body.error.code).toBe('CONSENT_REQUIRED');
    expect(complete).not.toHaveBeenCalled();
  });
});
