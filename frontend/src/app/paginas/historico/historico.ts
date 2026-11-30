import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable, toSignal } from '@angular/core/rxjs-interop';
import { FormControl, NonNullableFormBuilder, ReactiveFormsModule } from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { RouterLink } from '@angular/router';
import {
  Subject,
  catchError,
  debounceTime,
  distinctUntilChanged,
  map,
  of,
  startWith,
  switchMap,
} from 'rxjs';
import { GraficoPrecosComponente } from '../../componentes/grafico-precos/grafico-precos';
import { TabelaSeriePrecosComponente } from '../../componentes/tabela-serie-precos/tabela-serie-precos';
import { Fornecedor } from '../../modelos/fornecedor';
import { FiltroHistorico, HistoricoPreco, SeriePrecos } from '../../modelos/historico';
import { Importacao, StatusImportacao } from '../../modelos/importacao';
import { MODALIDADES_PRECO, ModalidadePreco } from '../../modelos/item-importado';
import { Pagina } from '../../modelos/pagina';
import { Produto } from '../../modelos/produto';
import { FornecedorService } from '../../servicos/fornecedor-service';
import { HistoricoService } from '../../servicos/historico-service';
import { ImportacaoService } from '../../servicos/importacao-service';
import { ProdutoService } from '../../servicos/produto-service';

export const ESPERA_BUSCA_PRODUTO_MS = 300;
const TAMANHO_MINIMO_BUSCA = 2;
const STATUS_COM_HISTORICO: StatusImportacao[] = ['CONCLUIDA', 'CONCLUIDA_COM_PENDENCIAS'];

@Component({
  selector: 'app-historico-pagina',
  imports: [
    CurrencyPipe,
    DatePipe,
    ReactiveFormsModule,
    RouterLink,
    MatAutocompleteModule,
    MatButtonModule,
    MatFormFieldModule,
    MatIconModule,
    MatInputModule,
    MatPaginatorModule,
    MatSelectModule,
    MatTableModule,
    GraficoPrecosComponente,
    TabelaSeriePrecosComponente,
  ],
  templateUrl: './historico.html',
  styleUrl: './historico.scss',
})
export class HistoricoPagina implements OnInit {
  private readonly construtor = inject(NonNullableFormBuilder);
  private readonly historicoService = inject(HistoricoService);
  private readonly produtoService = inject(ProdutoService);
  private readonly fornecedorService = inject(FornecedorService);
  private readonly importacaoService = inject(ImportacaoService);
  private readonly consultas = new Subject<number>();

  protected readonly tamanhoPagina = 20;
  protected readonly colunas = [
    'registradoEm',
    'produto',
    'modalidade',
    'fornecedor',
    'preco',
    'importacao',
  ];
  protected readonly pagina = signal<Pagina<HistoricoPreco> | null>(null);
  protected readonly carregando = signal(true);
  protected readonly fornecedores = signal<Fornecedor[]>([]);
  private readonly importacoesConcluidas = signal<Importacao[]>([]);
  protected readonly sugestoesProduto = signal<Produto[]>([]);
  protected readonly produtoEscolhido = signal<Produto | null>(null);
  protected readonly serie = signal<SeriePrecos | null>(null);

  protected readonly buscaProduto = new FormControl<string | Produto>('', { nonNullable: true });
  protected readonly filtros = this.construtor.group({
    fornecedorId: this.construtor.control<number | null>(null),
    importacaoId: this.construtor.control<string | null>(null),
  });

  private readonly fornecedorEscolhido = toSignal(this.filtros.controls.fornecedorId.valueChanges, {
    initialValue: null,
  });
  protected readonly importacoesDisponiveis = computed(() => {
    const fornecedorId = this.fornecedorEscolhido();
    return this.importacoesConcluidas().filter(
      (importacao) => fornecedorId === null || importacao.fornecedorId === fornecedorId,
    );
  });

  constructor() {
    this.consultas
      .pipe(
        switchMap((indice) => {
          this.carregando.set(true);
          return this.historicoService
            .consultar(this.filtroAtual(), indice)
            .pipe(catchError(() => of(null)));
        }),
        takeUntilDestroyed(),
      )
      .subscribe((resultado) => {
        if (resultado) {
          this.pagina.set(resultado);
        }
        this.carregando.set(false);
      });

    toObservable(this.produtoEscolhido)
      .pipe(
        map((produto) => produto?.id ?? null),
        distinctUntilChanged(),
        switchMap((produtoId) =>
          produtoId === null
            ? of(null)
            : this.historicoService.serie(produtoId).pipe(
                catchError(() => of(null)),
                startWith(null),
              ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((serie) => this.serie.set(serie));

    this.filtros.controls.fornecedorId.valueChanges
      .pipe(takeUntilDestroyed())
      .subscribe((fornecedorId) => this.descartarImportacaoDeOutroFornecedor(fornecedorId));

    this.filtros.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.consultas.next(0));

    this.buscaProduto.valueChanges
      .pipe(
        map((valor) => (typeof valor === 'string' ? valor.trim() : null)),
        debounceTime(ESPERA_BUSCA_PRODUTO_MS),
        distinctUntilChanged(),
        switchMap((texto) => {
          if (texto === null) {
            return of(null);
          }
          this.esquecerProdutoEscolhido();
          if (texto.length < TAMANHO_MINIMO_BUSCA) {
            return of([]);
          }
          return this.produtoService.listar({ nome: texto, categoria: '', status: '' }, 0).pipe(
            map((resultado) => resultado.itens),
            catchError(() => of([])),
          );
        }),
        takeUntilDestroyed(),
      )
      .subscribe((produtos) => {
        if (produtos !== null) {
          this.sugestoesProduto.set(produtos);
        }
      });
  }

  ngOnInit(): void {
    this.consultas.next(0);
    this.fornecedorService.listar().subscribe({
      next: (fornecedores) => this.fornecedores.set(fornecedores),
      error: () => this.fornecedores.set([]),
    });
    this.importacaoService.listar().subscribe({
      next: (importacoes) =>
        this.importacoesConcluidas.set(
          importacoes.filter((importacao) => STATUS_COM_HISTORICO.includes(importacao.status)),
        ),
      error: () => this.importacoesConcluidas.set([]),
    });
  }

  protected nomeDoProduto(valor: string | Produto | null): string {
    return typeof valor === 'string' ? valor : (valor?.nome ?? '');
  }

  protected escolherProduto(produto: Produto): void {
    this.produtoEscolhido.set(produto);
    this.consultas.next(0);
  }

  protected limparProduto(): void {
    this.buscaProduto.setValue('');
    this.esquecerProdutoEscolhido();
  }

  protected limparFiltros(): void {
    this.buscaProduto.setValue('');
    this.produtoEscolhido.set(null);
    this.filtros.reset();
  }

  protected possuiFiltro(): boolean {
    const filtro = this.filtroAtual();
    return Object.values(filtro).some((valor) => valor !== null);
  }

  protected mudarPagina(evento: PageEvent): void {
    this.consultas.next(evento.pageIndex);
  }

  protected modalidade(modalidadePreco: ModalidadePreco): string {
    return MODALIDADES_PRECO[modalidadePreco];
  }

  private filtroAtual(): FiltroHistorico {
    return {
      produtoId: this.produtoEscolhido()?.id ?? null,
      ...this.filtros.getRawValue(),
    };
  }

  private esquecerProdutoEscolhido(): void {
    if (this.produtoEscolhido() !== null) {
      this.produtoEscolhido.set(null);
      this.consultas.next(0);
    }
  }

  private descartarImportacaoDeOutroFornecedor(fornecedorId: number | null): void {
    const importacaoId = this.filtros.controls.importacaoId.value;
    const importacao = this.importacoesConcluidas().find((item) => item.id === importacaoId);
    if (fornecedorId !== null && importacao && importacao.fornecedorId !== fornecedorId) {
      this.filtros.controls.importacaoId.setValue(null, { emitEvent: false });
    }
  }
}
