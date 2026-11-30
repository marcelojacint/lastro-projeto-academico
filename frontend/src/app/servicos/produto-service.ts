import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Pagina } from '../modelos/pagina';
import { FiltroProduto, Produto, ProdutoRequisicao } from '../modelos/produto';

@Injectable({ providedIn: 'root' })
export class ProdutoService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/produtos';

  listar(filtro: FiltroProduto, pagina: number): Observable<Pagina<Produto>> {
    let parametros = new HttpParams().set('page', pagina);
    for (const nome of ['nome', 'categoria', 'status'] as const) {
      const texto = filtro[nome].trim();
      if (texto !== '') {
        parametros = parametros.set(nome, texto);
      }
    }
    if (filtro.reposicao) {
      parametros = parametros.set('reposicao', true);
    }
    return this.http.get<Pagina<Produto>>(this.url, { params: parametros });
  }

  buscar(id: number): Observable<Produto> {
    return this.http.get<Produto>(`${this.url}/${id}`);
  }

  cadastrar(produto: ProdutoRequisicao): Observable<Produto> {
    return this.http.post<Produto>(this.url, produto);
  }

  atualizar(id: number, produto: ProdutoRequisicao): Observable<Produto> {
    return this.http.put<Produto>(`${this.url}/${id}`, produto);
  }
}
