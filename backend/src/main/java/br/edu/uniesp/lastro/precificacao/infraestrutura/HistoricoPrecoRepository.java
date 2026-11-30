package br.edu.uniesp.lastro.precificacao.infraestrutura;

import br.edu.uniesp.lastro.precificacao.dominio.HistoricoPreco;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HistoricoPrecoRepository extends JpaRepository<HistoricoPreco, Long> {

    default Optional<HistoricoPreco> buscarUltimoPrecoValido(Long apresentacaoId, UUID importacaoIgnorada) {
        return findFirstByApresentacaoIdAndImportacaoIdNotOrderByRegistradoEmDescIdDesc(
                apresentacaoId, importacaoIgnorada);
    }

    Optional<HistoricoPreco> findFirstByApresentacaoIdAndImportacaoIdNotOrderByRegistradoEmDescIdDesc(
            Long apresentacaoId, UUID importacaoIgnorada);

    @Query(value = """
            select distinct on (h.apresentacao_id) h.*
            from historico_preco h
            join apresentacao_fornecedor a on a.id = h.apresentacao_id
            where a.fornecedor_id = :fornecedorId and h.importacao_id <> :importacaoIgnorada
            order by h.apresentacao_id, h.registrado_em desc, h.id desc
            """, nativeQuery = true)
    List<HistoricoPreco> listarUltimosPrecosValidosDoFornecedor(
            @Param("fornecedorId") Long fornecedorId, @Param("importacaoIgnorada") UUID importacaoIgnorada);

    @Query("""
            select new br.edu.uniesp.lastro.precificacao.infraestrutura.HistoricoDetalhado(
                h.id, h.registradoEm, h.preco, i.id, i.nomeArquivo, f.id, f.nome,
                a.id, a.referencia, a.descricaoOriginal, a.unidade, a.modalidadePreco, p.id, p.nome)
            from HistoricoPreco h
            join ApresentacaoFornecedor a on a.id = h.apresentacaoId
            join Importacao i on i.id = h.importacaoId
            join Fornecedor f on f.id = a.fornecedorId
            join VinculoProduto v on v.apresentacaoId = a.id and v.ativo = true
            join Produto p on p.id = v.produtoId
            where p.id = :produtoId
            order by h.registradoEm, h.id
            """)
    List<HistoricoDetalhado> listarDoProdutoEmOrdemCronologica(@Param("produtoId") Long produtoId);

    @Query("""
            select new br.edu.uniesp.lastro.precificacao.infraestrutura.UltimoPrecoApresentacao(
                a.id, f.id, f.nome, a.referencia, a.descricaoOriginal, a.unidade, a.modalidadePreco,
                h.preco, h.registradoEm, h.importacaoId)
            from HistoricoPreco h
            join ApresentacaoFornecedor a on a.id = h.apresentacaoId
            join Fornecedor f on f.id = a.fornecedorId
            join VinculoProduto v on v.apresentacaoId = a.id and v.ativo = true
            where v.produtoId = :produtoId
            and not exists (
                select 1 from HistoricoPreco recente
                where recente.apresentacaoId = h.apresentacaoId
                and (recente.registradoEm > h.registradoEm
                    or (recente.registradoEm = h.registradoEm and recente.id > h.id)))
            order by f.nome, a.descricaoOriginal, a.modalidadePreco
            """)
    List<UltimoPrecoApresentacao> listarUltimosPrecosDoProduto(@Param("produtoId") Long produtoId);

    @Query(value = """
            select new br.edu.uniesp.lastro.precificacao.infraestrutura.HistoricoDetalhado(
                h.id, h.registradoEm, h.preco, i.id, i.nomeArquivo, f.id, f.nome,
                a.id, a.referencia, a.descricaoOriginal, a.unidade, a.modalidadePreco, p.id, p.nome)
            from HistoricoPreco h
            join ApresentacaoFornecedor a on a.id = h.apresentacaoId
            join Importacao i on i.id = h.importacaoId
            join Fornecedor f on f.id = a.fornecedorId
            left join VinculoProduto v on v.apresentacaoId = a.id and v.ativo = true
            left join Produto p on p.id = v.produtoId
            where (:produtoId is null or p.id = :produtoId)
            and (:fornecedorId is null or a.fornecedorId = :fornecedorId)
            and (:importacaoId is null or h.importacaoId = :importacaoId)
            order by h.registradoEm desc, h.id desc
            """, countQuery = """
            select count(h)
            from HistoricoPreco h
            join ApresentacaoFornecedor a on a.id = h.apresentacaoId
            left join VinculoProduto v on v.apresentacaoId = a.id and v.ativo = true
            where (:produtoId is null or v.produtoId = :produtoId)
            and (:fornecedorId is null or a.fornecedorId = :fornecedorId)
            and (:importacaoId is null or h.importacaoId = :importacaoId)
            """)
    Page<HistoricoDetalhado> consultar(
            @Param("produtoId") Long produtoId,
            @Param("fornecedorId") Long fornecedorId,
            @Param("importacaoId") UUID importacaoId,
            Pageable pagina);
}
