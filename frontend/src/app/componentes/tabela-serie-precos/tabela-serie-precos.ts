import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { MatTableModule } from '@angular/material/table';
import { SerieApresentacao, SeriePrecos, rotuloDaSerie } from '../../modelos/historico';

@Component({
  selector: 'app-tabela-serie-precos',
  imports: [CurrencyPipe, DatePipe, MatTableModule],
  templateUrl: './tabela-serie-precos.html',
  styleUrl: './tabela-serie-precos.scss',
})
export class TabelaSeriePrecosComponente {
  readonly serie = input.required<SeriePrecos>();

  protected readonly colunas = computed(() => [
    'apresentacao',
    ...this.serie().importacoes.map((importacao) => importacao.importacaoId),
  ]);

  protected rotulo(apresentacao: SerieApresentacao): string {
    return rotuloDaSerie(apresentacao);
  }
}
