import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { LOCALE_ID } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { SeriePrecos } from '../../modelos/historico';
import { TabelaSeriePrecosComponente } from './tabela-serie-precos';

describe('TabelaSeriePrecosComponente', () => {
  let fixture: ComponentFixture<TabelaSeriePrecosComponente>;

  const serie: SeriePrecos = {
    produtoId: 7,
    produtoNome: 'Açúcar de coco',
    importacoes: [
      {
        importacaoId: 'imp-1',
        nomeArquivo: 'Fornecedor_1.pdf',
        fornecedorNome: 'Natural Sul',
        registradoEm: '2026-11-20T13:05:00',
      },
      {
        importacaoId: 'imp-2',
        nomeArquivo: 'Fornecedor_1_v2.pdf',
        fornecedorNome: 'Natural Sul',
        registradoEm: '2026-11-27T13:05:00',
      },
    ],
    series: [
      {
        apresentacaoId: 1,
        fornecedorId: 1,
        fornecedorNome: 'Natural Sul',
        referencia: '1076',
        descricao: 'ACUCAR DE COCO',
        unidade: 'KG',
        modalidadePreco: 'UNITARIO',
        precos: [32, 35],
      },
      {
        apresentacaoId: 2,
        fornecedorId: 2,
        fornecedorNome: 'Grão Bom',
        referencia: null,
        descricao: 'ACUCAR DE COCO',
        unidade: 'KG',
        modalidadePreco: 'FARDO',
        precos: [null, 30],
      },
    ],
  };

  beforeAll(() => registerLocaleData(localePt));

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TabelaSeriePrecosComponente],
      providers: [{ provide: LOCALE_ID, useValue: 'pt-BR' }],
    }).compileComponents();
    fixture = TestBed.createComponent(TabelaSeriePrecosComponente);
    fixture.componentRef.setInput('serie', serie);
    await fixture.whenStable();
  });

  function textos(seletor: string): string[] {
    return Array.from((fixture.nativeElement as HTMLElement).querySelectorAll(seletor)).map(
      (celula) => (celula.textContent ?? '').replace(/\s+/g, ' ').trim(),
    );
  }

  it('deve ter uma coluna por importacao com data e arquivo, da mais antiga para a mais recente', () => {
    expect(textos('th')).toEqual([
      'Apresentação',
      '20/11/2026 13:05 Fornecedor_1.pdf',
      '27/11/2026 13:05 Fornecedor_1_v2.pdf',
    ]);
  });

  it('deve ter uma linha por apresentacao com o preco de cada importacao', () => {
    const linhas = Array.from(
      (fixture.nativeElement as HTMLElement).querySelectorAll('tr.mat-mdc-row'),
    ).map((linha) =>
      Array.from(linha.querySelectorAll('td')).map((celula) =>
        (celula.textContent ?? '').replace(/\s+/g, ' ').trim(),
      ),
    );

    expect(linhas).toEqual([
      ['Natural Sul · Ref. 1076 · Unitário', 'R$ 32,00', 'R$ 35,00'],
      ['Grão Bom · Fardo', '—Sem preço nesta importação', 'R$ 30,00'],
    ]);
  });

  it('deve descrever a tabela numa legenda para leitor de tela', () => {
    expect(textos('caption')[0]).toBe(
      'Preço de cada apresentação de Açúcar de coco em cada importação, da mais antiga para a mais recente',
    );
  });
});
