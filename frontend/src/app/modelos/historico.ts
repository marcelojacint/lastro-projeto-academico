import { MODALIDADES_PRECO, ModalidadePreco } from './item-importado';

export interface FiltroHistorico {
  produtoId: number | null;
  fornecedorId: number | null;
  importacaoId: string | null;
}

export interface HistoricoPreco {
  id: number;
  registradoEm: string;
  preco: number;
  importacaoId: string;
  nomeArquivo: string;
  fornecedorId: number;
  fornecedorNome: string;
  apresentacaoId: number;
  referencia: string | null;
  descricao: string;
  unidade: string | null;
  modalidadePreco: ModalidadePreco;
  produtoId: number | null;
  produtoNome: string | null;
}

export interface ImportacaoDaSerie {
  importacaoId: string;
  nomeArquivo: string;
  fornecedorNome: string;
  registradoEm: string;
}

export interface SerieApresentacao {
  apresentacaoId: number;
  fornecedorId: number;
  fornecedorNome: string;
  referencia: string | null;
  descricao: string;
  unidade: string | null;
  modalidadePreco: ModalidadePreco;
  precos: (number | null)[];
}

export interface SeriePrecos {
  produtoId: number;
  produtoNome: string;
  importacoes: ImportacaoDaSerie[];
  series: SerieApresentacao[];
}

export function rotuloDaSerie(serie: SerieApresentacao): string {
  const partes = [serie.fornecedorNome];
  if (serie.referencia) {
    partes.push(`Ref. ${serie.referencia}`);
  }
  partes.push(MODALIDADES_PRECO[serie.modalidadePreco]);
  return partes.join(' · ');
}
