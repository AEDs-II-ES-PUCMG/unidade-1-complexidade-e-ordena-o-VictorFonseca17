import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Requisitos da oficina: ordenadores + comparadores, índices ordenados após carga,
 * busca binária por id e por descrição exata.
 */
class RequisitosOficinaTest {

    private static final Path FIXTURE_MINI = Path.of("test/fixtures/produtos-mini.txt");
    private static final Path PRODUTOS_GRANDE = Path.of("src/produtos.txt");

    @BeforeEach
    void limparEstadoApp() {
        resetUltimoIdProduto(10_000);
        AppOficina.produtos = null;
        AppOficina.produtosPorId = null;
        AppOficina.produtosPorDescricao = null;
        AppOficina.quantProdutos = 0;
    }

    @AfterEach
    void limparEstadoAppDepois() {
        AppOficina.produtos = null;
        AppOficina.produtosPorId = null;
        AppOficina.produtosPorDescricao = null;
        AppOficina.quantProdutos = 0;
    }

    static void resetUltimoIdProduto(int valor) {
        try {
            Field f = Produto.class.getDeclaredField("ultimoID");
            f.setAccessible(true);
            f.set(null, valor);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Não foi possível resetar ultimoID para testes", e);
        }
    }

    static Stream<Arguments> ordenadoresInteiros() {
        return Stream.of(
                Arguments.of(new BubbleSort<Integer>()),
                Arguments.of(new InsertionSort<Integer>()),
                Arguments.of(new SelectionSort<Integer>()),
                Arguments.of(new Mergesort<Integer>()));
    }

    @ParameterizedTest
    @MethodSource("ordenadoresInteiros")
    void ordenadores_ordenamInteirosNaturalmente(IOrdenador<Integer> ord) {
        Integer[] entrada = { 9, 2, 7, 2, 1, 0, 8 };
        Integer[] copia = Arrays.copyOf(entrada, entrada.length);
        Integer[] saida = ord.ordenar(copia);
        Integer[] esperado = Arrays.copyOf(entrada, entrada.length);
        Arrays.sort(esperado);
        assertArrayEquals(esperado, saida);
    }

    @ParameterizedTest
    @MethodSource("ordenadoresInteiros")
    void ordenadores_ordenamInteirosComComparatorReverso(IOrdenador<Integer> ord) {
        Integer[] entrada = { 1, 4, 2, 9 };
        Integer[] saida = ord.ordenar(Arrays.copyOf(entrada, entrada.length), Comparator.reverseOrder());
        assertArrayEquals(new Integer[] { 9, 4, 2, 1 }, saida);
    }

    static Stream<Arguments> ordenadoresProduto() {
        return Stream.of(
                Arguments.of(new BubbleSort<Produto>()),
                Arguments.of(new InsertionSort<Produto>()),
                Arguments.of(new SelectionSort<Produto>()),
                Arguments.of(new Mergesort<Produto>()));
    }

    @ParameterizedTest
    @MethodSource("ordenadoresProduto")
    void ordenadores_ordenamProdutosPorCodigo(IOrdenador<Produto> ord) {
        resetUltimoIdProduto(10_000);
        Produto[] entrada = {
                new ProdutoNaoPerecivel("Zzz produto", 1.0, 0.2),
                new ProdutoNaoPerecivel("Aaa produto", 1.0, 0.2),
                new ProdutoNaoPerecivel("Mmm produto", 1.0, 0.2)
        };
        Produto[] saida = ord.ordenar(Arrays.copyOf(entrada, entrada.length), new ComparadorPorCodigo());
        assertTrue(saida[0].hashCode() <= saida[1].hashCode());
        assertTrue(saida[1].hashCode() <= saida[2].hashCode());
    }

    @ParameterizedTest
    @MethodSource("ordenadoresProduto")
    void ordenadores_ordenamProdutosPorDescricao(IOrdenador<Produto> ord) {
        resetUltimoIdProduto(10_000);
        Produto[] entrada = {
                new ProdutoNaoPerecivel("Zebra item", 1.0, 0.2),
                new ProdutoNaoPerecivel("Alpha item", 1.0, 0.2),
                new ProdutoNaoPerecivel("Mike item", 1.0, 0.2)
        };
        Produto[] saida = ord.ordenar(Arrays.copyOf(entrada, entrada.length), new ComparadorPorDescricao());
        assertEquals("Alpha item", saida[0].getDescricao());
        assertEquals("Mike item", saida[1].getDescricao());
        assertEquals("Zebra item", saida[2].getDescricao());
    }

    @ParameterizedTest
    @MethodSource("ordenadoresInteiros")
    void ordenadores_fuzzAleatorio(IOrdenador<Integer> ord) {
        Random r = new Random(2026);
        for (int rep = 0; rep < 40; rep++) {
            int n = r.nextInt(50) + 1;
            Integer[] entrada = new Integer[n];
            for (int i = 0; i < n; i++) {
                entrada[i] = r.nextInt(2000) - 1000;
            }
            Integer[] saida = ord.ordenar(Arrays.copyOf(entrada, entrada.length));
            for (int i = 1; i < saida.length; i++) {
                final int idx = i;
                assertTrue(saida[idx - 1].compareTo(saida[idx]) <= 0,
                        () -> "Não ordenado na posição " + idx);
            }
        }
    }

    @Test
    void indicesAposCarregar_estaoOrdenadosPorIdEDescricao() {
        assumeTrue(Files.exists(FIXTURE_MINI), "Fixture em " + FIXTURE_MINI.toAbsolutePath());
        AppOficina.produtos = AppOficina.carregarProdutos(FIXTURE_MINI.toAbsolutePath().toString());
        assertNotNull(AppOficina.produtos);
        assertEquals(3, AppOficina.quantProdutos);
        AppOficina.prepararIndicesOrdenados();
        assertNotNull(AppOficina.produtosPorId);
        assertNotNull(AppOficina.produtosPorDescricao);
        assertOrdenadoPorId(AppOficina.produtosPorId, AppOficina.quantProdutos);
        assertOrdenadoPorDescricao(AppOficina.produtosPorDescricao, AppOficina.quantProdutos);
    }

    @Test
    void buscaBinaria_encontraPorIdEporDescricaoExata() {
        resetUltimoIdProduto(10_000);
        Produto a = new ProdutoNaoPerecivel("Zebra busca", 1.0, 0.2);
        Produto b = new ProdutoNaoPerecivel("Alpha busca", 1.0, 0.2);
        Produto c = new ProdutoNaoPerecivel("Mike busca", 1.0, 0.2);
        AppOficina.produtos = new Produto[] { b, c, a };
        AppOficina.quantProdutos = 3;
        AppOficina.prepararIndicesOrdenados();

        assertEquals(a, AppOficina.buscarProdutoPorId(a.hashCode()));
        assertEquals(b, AppOficina.buscarProdutoPorId(b.hashCode()));
        assertEquals(c, AppOficina.buscarProdutoPorId(c.hashCode()));

        assertEquals(a, AppOficina.buscarProdutoPorDescricao("Zebra busca"));
        assertEquals(b, AppOficina.buscarProdutoPorDescricao("Alpha busca"));
        assertEquals(c, AppOficina.buscarProdutoPorDescricao("Mike busca"));

        assertNull(AppOficina.buscarProdutoPorId(999_999));
        assertNull(AppOficina.buscarProdutoPorDescricao("Inexistente"));
    }

    @Test
    void embaralhar_naoInvalidaBuscaBinaria() {
        resetUltimoIdProduto(10_000);
        Produto a = new ProdutoNaoPerecivel("Um item", 1.0, 0.2);
        Produto b = new ProdutoNaoPerecivel("Dois item", 1.0, 0.2);
        AppOficina.produtos = new Produto[] { a, b };
        AppOficina.quantProdutos = 2;
        AppOficina.prepararIndicesOrdenados();
        AppOficina.embaralharProdutos();
        assertEquals(a, AppOficina.buscarProdutoPorId(a.hashCode()));
        assertEquals(b, AppOficina.buscarProdutoPorDescricao("Dois item"));
    }

    @Test
    void arquivoProdutosGrande_carregaEindicesConsistentes() {
        assumeTrue(Files.exists(PRODUTOS_GRANDE), "Arquivo opcional " + PRODUTOS_GRANDE);
        AppOficina.produtos = AppOficina.carregarProdutos(PRODUTOS_GRANDE.toString());
        assertNotNull(AppOficina.produtos);
        assertTrue(AppOficina.quantProdutos > 100);
        AppOficina.prepararIndicesOrdenados();
        assertOrdenadoPorId(AppOficina.produtosPorId, AppOficina.quantProdutos);
        assertOrdenadoPorDescricao(AppOficina.produtosPorDescricao, AppOficina.quantProdutos);
        int amostra = AppOficina.produtos[0].hashCode();
        assertEquals(AppOficina.produtos[0], AppOficina.buscarProdutoPorId(amostra));
    }

    private static void assertOrdenadoPorId(Produto[] arr, int n) {
        for (int i = 1; i < n; i++) {
            assertTrue(arr[i - 1].hashCode() <= arr[i].hashCode(), "Ordem por id em " + i);
        }
    }

    private static void assertOrdenadoPorDescricao(Produto[] arr, int n) {
        for (int i = 1; i < n; i++) {
            assertTrue(arr[i - 1].getDescricao().compareTo(arr[i].getDescricao()) <= 0,
                    "Ordem por descrição em " + i);
        }
    }
}
