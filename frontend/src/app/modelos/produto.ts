import { ApresentacaoStatus } from './importacao';

export type StatusProduto = 'ATIVO' | 'INATIVO';

export interface ProdutoRequisicao {
  codigo: string | null;
  nome: string;
  categoria: string | null;
  unidade: string | null;
  precoCompra: number | null;
  precoVenda: number;
  estoqueAtual: number | null;
  estoqueMinimo: number | null;
  status: StatusProduto;
}

export interface Produto extends ProdutoRequisicao {
  id: number;
  reposicao: boolean;
  criadoEm: string;
  atualizadoEm: string;
}

export interface FiltroProduto {
  nome: string;
  categoria: string;
  status: StatusProduto | '';
  reposicao?: boolean;
}

export const REPOSICAO: ApresentacaoStatus = {
  rotulo: 'Repor',
  icone: 'production_quantity_limits',
  tom: 'pendente',
};
