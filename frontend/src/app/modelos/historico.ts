import { ModalidadePreco } from './item-importado';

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
