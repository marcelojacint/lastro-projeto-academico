import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { FiltroHistorico, HistoricoPreco, SeriePrecos } from '../modelos/historico';
import { Pagina } from '../modelos/pagina';

@Injectable({ providedIn: 'root' })
export class HistoricoService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/historico';

  consultar(filtro: FiltroHistorico, pagina: number): Observable<Pagina<HistoricoPreco>> {
    let parametros = new HttpParams().set('page', pagina);
    for (const [nome, valor] of Object.entries(filtro)) {
      if (valor !== null) {
        parametros = parametros.set(nome, valor);
      }
    }
    return this.http.get<Pagina<HistoricoPreco>>(this.url, { params: parametros });
  }

  serie(produtoId: number): Observable<SeriePrecos> {
    return this.http.get<SeriePrecos>(`${this.url}/serie`, {
      params: new HttpParams().set('produtoId', produtoId),
    });
  }
}
