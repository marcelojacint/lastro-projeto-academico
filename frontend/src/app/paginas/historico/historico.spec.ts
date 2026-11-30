import { registerLocaleData } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import {
  HttpTestingController,
  TestRequest,
  provideHttpClientTesting,
} from '@angular/common/http/testing';
import localePt from '@angular/common/locales/pt';
import { ComponentFixture, DeferBlockBehavior, TestBed } from '@angular/core/testing';
import { MatPaginatorIntl } from '@angular/material/paginator';
import { provideRouter } from '@angular/router';
import { Fornecedor } from '../../modelos/fornecedor';
import { HistoricoPreco, SeriePrecos } from '../../modelos/historico';
import { Importacao, StatusImportacao } from '../../modelos/importacao';
import { Pagina } from '../../modelos/pagina';
import { Produto } from '../../modelos/produto';
import { PaginadorIntl } from '../../servicos/paginador-intl';
import { ESPERA_BUSCA_PRODUTO_MS, HistoricoPagina } from './historico';

describe('HistoricoPagina', () => {
  let fixture: ComponentFixture<HistoricoPagina>;
  let http: HttpTestingController;

  beforeAll(() => registerLocaleData(localePt));

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HistoricoPagina],
      deferBlockBehavior: DeferBlockBehavior.Manual,
      providers: [
        provideRouter([{ path: '**', children: [] }]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: MatPaginatorIntl, useClass: PaginadorIntl },
      ],
    }).compileComponents();
    fixture = TestBed.createComponent(HistoricoPagina);
    http = TestBed.inject(HttpTestingController);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  function elemento(): HTMLElement {
    return fixture.nativeElement as HTMLElement;
  }

  function texto(seletor: string): string {
    return elemento().querySelector(seletor)?.textContent?.replace(/\s+/g, ' ').trim() ?? '';
  }

  function consulta(parametros: Record<string, string>): TestRequest {
    return http.expectOne(
      (requisicao) =>
        requisicao.method === 'GET' &&
        requisicao.url === '/api/historico' &&
        requisicao.params.keys().length === Object.keys(parametros).length &&
        Object.entries(parametros).every(([nome, valor]) => requisicao.params.get(nome) === valor),
    );
  }

  async function responder(
    requisicao: TestRequest,
    resposta: Pagina<HistoricoPreco>,
  ): Promise<void> {
    requisicao.flush(resposta);
    await fixture.whenStable();
  }

  async function carregarOpcoes(
    fornecedores: Fornecedor[] = [],
    importacoes: Importacao[] = [],
  ): Promise<void> {
    http.expectOne({ method: 'GET', url: '/api/fornecedores' }).flush(fornecedores);
    http.expectOne({ method: 'GET', url: '/api/importacoes' }).flush(importacoes);
    await fixture.whenStable();
  }

  async function abrirSelecao(indice: number): Promise<HTMLElement[]> {
    const selecao = elemento().querySelectorAll<HTMLElement>('mat-select')[indice];
    selecao.querySelector<HTMLElement>('.mat-mdc-select-trigger')!.click();
    await fixture.whenStable();
    const painel = document.getElementById(selecao.getAttribute('aria-controls')!)!;
    return Array.from(painel.querySelectorAll<HTMLElement>('mat-option'));
  }

  function textoDasOpcoes(opcoes: HTMLElement[]): string[] {
    return opcoes.map((opcao) => opcao.textContent?.replace(/\s+/g, ' ').trim() ?? '');
  }

  async function escolher(indice: number, rotulo: string): Promise<void> {
    const opcoes = await abrirSelecao(indice);
    opcoes.find((opcao) => opcao.textContent?.includes(rotulo))!.click();
    await fixture.whenStable();
  }

  async function buscarProduto(valor: string): Promise<void> {
    const entrada = elemento().querySelector<HTMLInputElement>('input[matInput]')!;
    entrada.focus();
    entrada.value = valor;
    entrada.dispatchEvent(new Event('input'));
    await new Promise((pronto) => setTimeout(pronto, ESPERA_BUSCA_PRODUTO_MS + 50));
    await fixture.whenStable();
  }

  function fornecedor(id: number, nome: string): Fornecedor {
    return {
      id,
      nome,
      cnpj: null,
      contato: null,
      layoutPdf: 'TABELA_REFERENCIA',
      ativo: true,
      criadoEm: '2026-11-24T10:00:00Z',
      atualizadoEm: '2026-11-24T10:00:00Z',
    };
  }

  function importacao(
    id: string,
    fornecedorId: number,
    status: StatusImportacao = 'CONCLUIDA',
  ): Importacao {
    return {
      id,
      fornecedorId,
      fornecedorNome: `Fornecedor ${fornecedorId}`,
      nomeArquivo: `${id}.pdf`,
      tamanhoBytes: 2048,
      hashSha256: 'a'.repeat(64),
      recebidaEm: '2026-11-25T13:00:00Z',
      concluidaEm: '2026-11-25T13:05:00Z',
      status,
      totalItens: 4,
      itensValidos: 4,
      itensPendentes: 0,
      motivoFalha: null,
    };
  }

  function produto(id: number, nome: string): Produto {
    return {
      id,
      codigo: null,
      nome,
      categoria: null,
      unidade: null,
      precoCompra: null,
      precoVenda: 10,
      estoqueAtual: 0,
      estoqueMinimo: 0,
      reposicao: false,
      status: 'ATIVO',
      criadoEm: '2026-11-23T10:00:00Z',
      atualizadoEm: '2026-11-23T10:00:00Z',
    };
  }

  function historico(id: number, dados: Partial<HistoricoPreco> = {}): HistoricoPreco {
    return {
      id,
      registradoEm: '2026-11-25T13:05:00Z',
      preco: 35,
      importacaoId: 'imp-1',
      nomeArquivo: 'Fornecedor_1.pdf',
      fornecedorId: 1,
      fornecedorNome: 'Natural Sul',
      apresentacaoId: 5,
      referencia: '1076',
      descricao: 'ACUCAR DE COCO',
      unidade: 'KG',
      modalidadePreco: 'UNITARIO',
      produtoId: 7,
      produtoNome: 'Açúcar de coco',
      ...dados,
    };
  }

  function pagina(
    itens: HistoricoPreco[],
    numero = 0,
    totalItens = itens.length,
  ): Pagina<HistoricoPreco> {
    return {
      itens,
      pagina: numero,
      tamanho: 20,
      totalItens,
      totalPaginas: Math.ceil(totalItens / 20),
    };
  }

  function serie(dados: Partial<SeriePrecos> = {}): SeriePrecos {
    return {
      produtoId: 7,
      produtoNome: 'Açúcar de coco',
      importacoes: [],
      series: [],
      ...dados,
    };
  }

  function pedidoDaSerie(produtoId: string): TestRequest {
    return http.expectOne(
      (requisicao) =>
        requisicao.url === '/api/historico/serie' &&
        requisicao.params.get('produtoId') === produtoId,
    );
  }

  async function escolherAcucarDeCoco(): Promise<void> {
    await buscarProduto('acu');
    http
      .expectOne((pedido) => pedido.url === '/api/produtos' && pedido.params.get('nome') === 'acu')
      .flush({
        itens: [produto(7, 'Açúcar de coco')],
        pagina: 0,
        tamanho: 20,
        totalItens: 1,
        totalPaginas: 1,
      });
    await fixture.whenStable();
    document.querySelector<HTMLElement>('mat-option')!.click();
    await fixture.whenStable();
  }

  function linhas(): string[][] {
    return Array.from(elemento().querySelectorAll('tr[mat-row]')).map((linha) =>
      Array.from(linha.querySelectorAll('td')).map(
        (celula) => celula.textContent?.replace(/\s+/g, ' ').trim() ?? '',
      ),
    );
  }

  it('deve listar data, produto, modalidade, fornecedor e preco com link para a importacao de origem', async () => {
    await responder(
      consulta({ page: '0' }),
      pagina([
        historico(2, { preco: 1234.5, modalidadePreco: 'FARDO', importacaoId: 'imp-2' }),
        historico(1, { produtoNome: null, referencia: null, unidade: null }),
      ]),
    );
    await carregarOpcoes();

    expect(linhas()[0].slice(0, 5)).toEqual([
      expect.stringMatching(/^25\/11\/2026 \d{2}:05$/),
      'Açúcar de coco Ref. 1076 · ACUCAR DE COCO · KG',
      'Fardo',
      'Natural Sul',
      'R$ 1.234,50',
    ]);
    expect(linhas()[1][1]).toBe('Sem produto associado ACUCAR DE COCO');
    const links = Array.from(elemento().querySelectorAll('tr[mat-row] a')).map((link) => [
      link.textContent?.trim(),
      link.getAttribute('href'),
    ]);
    expect(links).toEqual([
      ['Fornecedor_1.pdf', '/importacoes/imp-2/comparacao'],
      ['Fornecedor_1.pdf', '/importacoes/imp-1/comparacao'],
    ]);
  });

  it('deve combinar fornecedor e importacao e oferecer so importacoes concluidas do fornecedor', async () => {
    await responder(consulta({ page: '0' }), pagina([historico(1)]));
    await carregarOpcoes(
      [fornecedor(1, 'Natural Sul'), fornecedor(2, 'Grão Bom')],
      [
        importacao('nat-1', 1),
        importacao('nat-2', 1, 'EM_CONFERENCIA'),
        importacao('grao-1', 2, 'CONCLUIDA_COM_PENDENCIAS'),
      ],
    );

    await escolher(0, 'Natural Sul');
    await responder(consulta({ page: '0', fornecedorId: '1' }), pagina([historico(1)]));

    const opcoes = await abrirSelecao(1);
    expect(textoDasOpcoes(opcoes)).toEqual([
      'Todas',
      expect.stringMatching(/^25\/11\/2026 \d{2}:05 · nat-1\.pdf$/),
    ]);
    opcoes[1].click();
    await fixture.whenStable();

    await responder(consulta({ page: '0', fornecedorId: '1', importacaoId: 'nat-1' }), pagina([]));
    expect(texto('.lista-vazia')).toBe('Nenhum preço encontrado com os filtros informados.');
  });

  it('deve descartar a importacao escolhida quando o fornecedor muda para outro', async () => {
    await responder(consulta({ page: '0' }), pagina([]));
    await carregarOpcoes(
      [fornecedor(1, 'Natural Sul'), fornecedor(2, 'Grão Bom')],
      [importacao('nat-1', 1), importacao('grao-1', 2)],
    );

    await escolher(1, 'nat-1.pdf');
    await responder(consulta({ page: '0', importacaoId: 'nat-1' }), pagina([]));

    await escolher(0, 'Grão Bom');
    await responder(consulta({ page: '0', fornecedorId: '2' }), pagina([]));
  });

  it('deve filtrar pelo produto escolhido na busca e voltar a todos ao limpar', async () => {
    await responder(consulta({ page: '0' }), pagina([]));
    await carregarOpcoes();

    await buscarProduto('acu');
    const busca = http.expectOne(
      (pedido) => pedido.url === '/api/produtos' && pedido.params.get('nome') === 'acu',
    );
    expect(busca.request.params.has('status')).toBe(false);
    busca.flush({
      itens: [produto(7, 'Açúcar de coco'), produto(8, 'Açúcar mascavo')],
      pagina: 0,
      tamanho: 20,
      totalItens: 2,
      totalPaginas: 1,
    });
    await fixture.whenStable();

    const opcoes = Array.from(document.querySelectorAll<HTMLElement>('mat-option'));
    expect(textoDasOpcoes(opcoes)).toEqual(['Açúcar de coco', 'Açúcar mascavo']);
    opcoes[0].click();
    await fixture.whenStable();
    await responder(consulta({ page: '0', produtoId: '7' }), pagina([historico(1)]));
    pedidoDaSerie('7').flush(serie());
    await fixture.whenStable();
    expect(linhas()).toHaveLength(1);
    expect(elemento().querySelector('section.evolucao')).toBeNull();

    elemento().querySelector<HTMLButtonElement>('button[aria-label="Limpar produto"]')!.click();
    await fixture.whenStable();
    await responder(consulta({ page: '0' }), pagina([historico(1), historico(2)]));
    await new Promise((pronto) => setTimeout(pronto, ESPERA_BUSCA_PRODUTO_MS + 50));
    expect(linhas()).toHaveLength(2);
  });

  it('deve mostrar a evolucao do preco do produto escolhido com grafico e tabela', async () => {
    await responder(consulta({ page: '0' }), pagina([]));
    await carregarOpcoes();

    await escolherAcucarDeCoco();
    await responder(consulta({ page: '0', produtoId: '7' }), pagina([historico(1)]));
    pedidoDaSerie('7').flush(
      serie({
        importacoes: [
          {
            importacaoId: 'imp-1',
            nomeArquivo: 'Fornecedor_1.pdf',
            fornecedorNome: 'Natural Sul',
            registradoEm: '2026-11-20T13:05:00Z',
          },
          {
            importacaoId: 'imp-2',
            nomeArquivo: 'Fornecedor_1_v2.pdf',
            fornecedorNome: 'Natural Sul',
            registradoEm: '2026-11-27T13:05:00Z',
          },
        ],
        series: [
          {
            apresentacaoId: 5,
            fornecedorId: 1,
            fornecedorNome: 'Natural Sul',
            referencia: '1076',
            descricao: 'ACUCAR DE COCO',
            unidade: 'KG',
            modalidadePreco: 'UNITARIO',
            precos: [32, 35],
          },
          {
            apresentacaoId: 6,
            fornecedorId: 1,
            fornecedorNome: 'Natural Sul',
            referencia: '1076',
            descricao: 'ACUCAR DE COCO',
            unidade: 'KG',
            modalidadePreco: 'FARDO',
            precos: [32, 32],
          },
        ],
      }),
    );
    await fixture.whenStable();

    expect(texto('section.evolucao h2')).toBe('Evolução do preço');
    expect(texto('section.evolucao .explicacao')).toContain(
      'Todas as apresentações de Açúcar de coco, em todos os fornecedores.',
    );
    expect(elemento().querySelector('section.evolucao .espaco-grafico')).not.toBeNull();
    expect(
      elemento().querySelectorAll('section.evolucao app-tabela-serie-precos tr[mat-row]'),
    ).toHaveLength(2);

    elemento().querySelector<HTMLButtonElement>('button[aria-label="Limpar produto"]')!.click();
    await fixture.whenStable();
    await responder(consulta({ page: '0' }), pagina([]));
    expect(elemento().querySelector('section.evolucao')).toBeNull();
  });

  it('deve paginar de vinte em vinte e pedir a proxima pagina com os mesmos filtros', async () => {
    await responder(consulta({ page: '0' }), pagina([]));
    await carregarOpcoes([fornecedor(1, 'Natural Sul')]);
    await escolher(0, 'Natural Sul');
    const primeiros = Array.from({ length: 20 }, (_, indice) => historico(indice + 1));
    await responder(consulta({ page: '0', fornecedorId: '1' }), pagina(primeiros, 0, 21));

    expect(linhas()).toHaveLength(20);
    expect(texto('.mat-mdc-paginator-range-label')).toBe('1 – 20 de 21');

    elemento().querySelector<HTMLButtonElement>('.mat-mdc-paginator-navigation-next')!.click();

    await responder(consulta({ page: '1', fornecedorId: '1' }), pagina([historico(21)], 1, 21));
    expect(linhas()).toHaveLength(1);
    expect(texto('.mat-mdc-paginator-range-label')).toBe('21 – 21 de 21');
  });

  it('deve explicar quando ainda nao ha precos no historico', async () => {
    await responder(consulta({ page: '0' }), pagina([]));
    await carregarOpcoes();

    expect(elemento().querySelector('table')).toBeNull();
    const paragrafos = Array.from(elemento().querySelectorAll('.lista-vazia p')).map((paragrafo) =>
      paragrafo.textContent?.trim(),
    );
    expect(paragrafos).toEqual([
      'Nenhum preço registrado ainda.',
      'Os preços entram no histórico quando uma importação é concluída.',
    ]);
  });
});
