import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { SerieApresentacao, SeriePrecos } from '../../modelos/historico';
import {
  CORES_DAS_SERIES,
  MAXIMO_SERIES_NO_GRAFICO,
  PONTOS_DAS_SERIES,
  TRACOS_DAS_SERIES,
  descricaoDoGrafico,
  montarDados,
} from './grafico-precos';

describe('GraficoPrecosComponente', () => {
  beforeAll(() => registerLocaleData(localePt));

  function apresentacao(
    apresentacaoId: number,
    dados: Partial<SerieApresentacao> = {},
  ): SerieApresentacao {
    return {
      apresentacaoId,
      fornecedorId: 1,
      fornecedorNome: 'Natural Sul',
      referencia: '1076',
      descricao: 'ACUCAR DE COCO',
      unidade: 'KG',
      modalidadePreco: 'UNITARIO',
      precos: [32, 35],
      ...dados,
    };
  }

  function serie(series: SerieApresentacao[]): SeriePrecos {
    return {
      produtoId: 7,
      produtoNome: 'Açúcar de coco',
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
      series,
    };
  }

  it('deve montar uma linha por apresentacao com os precos alinhados as importacoes', () => {
    const dados = montarDados(
      serie([apresentacao(1), apresentacao(2, { modalidadePreco: 'FARDO', precos: [32, null] })]),
    );

    expect(dados.labels).toHaveLength(2);
    expect(dados.datasets.map((linha) => linha.label)).toEqual([
      'Natural Sul · Ref. 1076 · Unitário',
      'Natural Sul · Ref. 1076 · Fardo',
    ]);
    expect(dados.datasets.map((linha) => linha.data)).toEqual([
      [32, 35],
      [32, null],
    ]);
    expect(dados.datasets.every((linha) => linha.spanGaps === true)).toBe(true);
  });

  it('deve diferenciar as linhas por cor, formato do ponto e traco na ordem fixa', () => {
    const series = Array.from({ length: 4 }, (_, indice) => apresentacao(indice + 1));

    const dados = montarDados(serie(series));

    expect(dados.datasets.map((linha) => linha.borderColor)).toEqual(CORES_DAS_SERIES.slice(0, 4));
    expect(dados.datasets.map((linha) => linha.pointStyle)).toEqual(PONTOS_DAS_SERIES.slice(0, 4));
    expect(dados.datasets.map((linha) => linha.borderDash)).toEqual(TRACOS_DAS_SERIES.slice(0, 4));
    expect(new Set(PONTOS_DAS_SERIES).size).toBe(MAXIMO_SERIES_NO_GRAFICO);
    expect(new Set(TRACOS_DAS_SERIES.map((traco) => traco.join(','))).size).toBe(
      MAXIMO_SERIES_NO_GRAFICO,
    );
  });

  it('deve limitar o grafico a seis linhas sem repetir cor', () => {
    const series = Array.from({ length: 8 }, (_, indice) => apresentacao(indice + 1));

    const dados = montarDados(serie(series));

    expect(dados.datasets).toHaveLength(MAXIMO_SERIES_NO_GRAFICO);
    expect(new Set(dados.datasets.map((linha) => linha.borderColor)).size).toBe(
      MAXIMO_SERIES_NO_GRAFICO,
    );
  });

  it('deve descrever o grafico para leitor de tela e apontar para a tabela', () => {
    expect(descricaoDoGrafico(serie([apresentacao(1), apresentacao(2)]))).toBe(
      'Gráfico de linhas com a evolução do preço de Açúcar de coco: 2 apresentações em 2 importações. Os valores estão na tabela a seguir.',
    );
  });
});
