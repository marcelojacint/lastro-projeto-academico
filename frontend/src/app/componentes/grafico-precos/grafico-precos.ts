import { formatDate } from '@angular/common';
import { Component, ElementRef, computed, inject, input } from '@angular/core';
import {
  CategoryScale,
  ChartData,
  ChartOptions,
  Legend,
  LineController,
  LineElement,
  LinearScale,
  PointElement,
  PointStyle,
  Tooltip,
} from 'chart.js';
import { BaseChartDirective, provideCharts } from 'ng2-charts';
import { ImportacaoDaSerie, SeriePrecos, rotuloDaSerie } from '../../modelos/historico';

export const MAXIMO_SERIES_NO_GRAFICO = 6;

export const CORES_DAS_SERIES = ['#257de0', '#f47230', '#00b894', '#f2a600', '#ee7fac', '#008a17'];
export const PONTOS_DAS_SERIES: PointStyle[] = [
  'circle',
  'rect',
  'triangle',
  'rectRot',
  'crossRot',
  'star',
];
export const TRACOS_DAS_SERIES: number[][] = [[], [8, 4], [2, 4], [12, 4, 2, 4], [4, 4], [1, 3]];

interface CoresDoTema {
  texto: string;
  textoSecundario: string;
  grade: string;
  superficie: string;
}

const CORES_PADRAO: CoresDoTema = {
  texto: '#1a1b20',
  textoSecundario: '#44474e',
  grade: '#c4c6d0',
  superficie: '#f9f9ff',
};

const MOEDA = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' });

export function montarDados(
  serie: SeriePrecos,
  superficie = CORES_PADRAO.superficie,
): ChartData<'line', (number | null)[], string> {
  return {
    labels: serie.importacoes.map((importacao) =>
      formatDate(importacao.registradoEm, 'dd/MM HH:mm', 'pt-BR'),
    ),
    datasets: serie.series.slice(0, MAXIMO_SERIES_NO_GRAFICO).map((apresentacao, indice) => ({
      label: rotuloDaSerie(apresentacao),
      data: apresentacao.precos,
      borderColor: CORES_DAS_SERIES[indice],
      backgroundColor: CORES_DAS_SERIES[indice],
      borderWidth: 2,
      borderDash: TRACOS_DAS_SERIES[indice],
      pointStyle: PONTOS_DAS_SERIES[indice],
      pointRadius: 7,
      pointHoverRadius: 9,
      pointBackgroundColor: CORES_DAS_SERIES[indice],
      pointBorderColor: superficie,
      pointBorderWidth: 1.5,
      spanGaps: true,
      tension: 0,
    })),
  };
}

export function descricaoDoGrafico(serie: SeriePrecos): string {
  const linhas = Math.min(serie.series.length, MAXIMO_SERIES_NO_GRAFICO);
  const apresentacoes = linhas === 1 ? '1 apresentação' : `${linhas} apresentações`;
  const importacoes =
    serie.importacoes.length === 1 ? '1 importação' : `${serie.importacoes.length} importações`;
  return `Gráfico de linhas com a evolução do preço de ${serie.produtoNome}: ${apresentacoes} em ${importacoes}. Os valores estão na tabela a seguir.`;
}

function tituloDaImportacao(importacao: ImportacaoDaSerie): string {
  const data = formatDate(importacao.registradoEm, 'dd/MM/yyyy HH:mm', 'pt-BR');
  return `${data} · ${importacao.nomeArquivo} · ${importacao.fornecedorNome}`;
}

function corDoTema(hospedeiro: HTMLElement, token: string, padrao: string): string {
  const sonda = document.createElement('span');
  sonda.style.color = `var(${token})`;
  hospedeiro.appendChild(sonda);
  const cor = getComputedStyle(sonda).color;
  sonda.remove();
  return cor.startsWith('rgb') || cor.startsWith('#') ? cor : padrao;
}

@Component({
  selector: 'app-grafico-precos',
  imports: [BaseChartDirective],
  providers: [
    provideCharts({
      registerables: [
        LineController,
        LineElement,
        PointElement,
        CategoryScale,
        LinearScale,
        Tooltip,
        Legend,
      ],
    }),
  ],
  templateUrl: './grafico-precos.html',
  styleUrl: './grafico-precos.scss',
})
export class GraficoPrecosComponente {
  private readonly hospedeiro = inject<ElementRef<HTMLElement>>(ElementRef);

  readonly serie = input.required<SeriePrecos>();

  protected readonly maximo = MAXIMO_SERIES_NO_GRAFICO;
  private readonly cores = computed<CoresDoTema>(() => {
    const elemento = this.hospedeiro.nativeElement;
    return {
      texto: corDoTema(elemento, '--mat-sys-on-surface', CORES_PADRAO.texto),
      textoSecundario: corDoTema(
        elemento,
        '--mat-sys-on-surface-variant',
        CORES_PADRAO.textoSecundario,
      ),
      grade: corDoTema(elemento, '--mat-sys-outline-variant', CORES_PADRAO.grade),
      superficie: corDoTema(elemento, '--mat-sys-surface', CORES_PADRAO.superficie),
    };
  });

  protected readonly dados = computed(() => montarDados(this.serie(), this.cores().superficie));
  protected readonly descricao = computed(() => descricaoDoGrafico(this.serie()));
  protected readonly opcoes = computed<ChartOptions<'line'>>(() => {
    const serie = this.serie();
    const cores = this.cores();
    return {
      responsive: true,
      maintainAspectRatio: false,
      animation: false,
      interaction: { mode: 'index', intersect: false },
      plugins: {
        legend: {
          display: serie.series.length > 1,
          position: 'bottom',
          labels: { usePointStyle: true, color: cores.texto, padding: 16 },
        },
        tooltip: {
          callbacks: {
            title: (itens) =>
              itens.length > 0 ? tituloDaImportacao(serie.importacoes[itens[0].dataIndex]) : '',
            label: (item) => `${item.dataset.label}: ${MOEDA.format(item.parsed.y ?? 0)}`,
          },
        },
      },
      scales: {
        x: {
          grid: { display: false },
          border: { color: cores.grade },
          ticks: { color: cores.textoSecundario },
        },
        y: {
          grace: '10%',
          grid: { color: cores.grade },
          border: { display: false },
          ticks: {
            color: cores.textoSecundario,
            callback: (valor) => MOEDA.format(Number(valor)),
          },
        },
      },
    };
  });
}
