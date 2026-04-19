
import java.io.File;
import java.io.FileNotFoundException;
import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;

/**
 * MIT License
 *
 * Copyright(c) 2022-25 João Caram <caram@pucminas.br>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

public class AppOficina {

    static final int MAX_PEDIDOS = 100;
    static Produto[] produtos;
    /** Cópia ordenada por identificador (id) — usada em busca binária. */
    static Produto[] produtosPorId;
    /** Cópia ordenada por descrição — usada em busca binária. */
    static Produto[] produtosPorDescricao;
    static int quantProdutos = 0;
    static String nomeArquivoDados = "produtos.txt";
    static IOrdenador<Produto> ordenador;

    // #region utilidades
    static Scanner teclado;

    

    static <T extends Number> T lerNumero(String mensagem, Class<T> classe) {
        System.out.print(mensagem + ": ");
        T valor;
        try {
            valor = classe.getConstructor(String.class).newInstance(teclado.nextLine());
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException | InvocationTargetException
                | NoSuchMethodException | SecurityException e) {
            return null;
        }
        return valor;
    }

    static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void pausa() {
        System.out.println("Tecle Enter para continuar.");
        teclado.nextLine();
    }

    static void cabecalho() {
        limparTela();
        System.out.println("XULAMBS COMÉRCIO DE COISINHAS v0.2\n================");
    }
    

    static int exibirMenuPrincipal() {
        cabecalho();
        System.out.println("1 - Procurar produto");
        System.out.println("2 - Filtrar produtos por preço máximo");
        System.out.println("3 - Ordenar produtos");
        System.out.println("4 - Embaralhar produtos");
        System.out.println("5 - Listar produtos");
        System.out.println("0 - Finalizar");
       
        return lerNumero("Digite sua opção", Integer.class);
    }

    static int exibirMenuOrdenadores() {
        cabecalho();
        System.out.println("1 - Bolha");
        System.out.println("2 - Inserção");
        System.out.println("3 - Seleção");
        System.out.println("4 - Mergesort");
        System.out.println("0 - Finalizar");
       
        return lerNumero("Digite sua opção", Integer.class);
    }

    static int exibirMenuComparadores() {
        cabecalho();
        System.out.println("1 - Padrão");
        System.out.println("2 - Por código");
        
        return lerNumero("Digite sua opção", Integer.class);
    }

    // #endregion
    static Produto[] carregarProdutos(String nomeArquivo){
        quantProdutos = 0;
        Scanner dados;
        Produto[] dadosCarregados;
        try{
            dados = new Scanner(new File(nomeArquivo));
            int tamanho = Integer.parseInt(dados.nextLine());
            
            dadosCarregados = new Produto[tamanho];
            while (dados.hasNextLine()) {
                Produto novoProduto = Produto.criarDoTexto(dados.nextLine());
                dadosCarregados[quantProdutos] = novoProduto;
                quantProdutos++;
            }
            dados.close();
        }catch (FileNotFoundException fex){
            System.out.println("Arquivo não encontrado. Produtos não carregados");
            dadosCarregados = null;
        }
        return dadosCarregados;
    }

    /** Após carregar ou alterar produtos, mantém cópias ordenadas para busca binária (Tarefa 2). */
    static void prepararIndicesOrdenados() {
        if (produtos == null || quantProdutos == 0) {
            produtosPorId = new Produto[0];
            produtosPorDescricao = new Produto[0];
            return;
        }
        Produto[] baseId = Arrays.copyOf(produtos, quantProdutos);
        Mergesort<Produto> msId = new Mergesort<>();
        produtosPorId = msId.ordenar(baseId, new ComparadorPorCodigo());
        Produto[] baseDesc = Arrays.copyOf(produtos, quantProdutos);
        Mergesort<Produto> msDesc = new Mergesort<>();
        produtosPorDescricao = msDesc.ordenar(baseDesc, new ComparadorPorDescricao());
    }

    static Produto buscarProdutoPorId(int id) {
        if (produtosPorId == null || quantProdutos == 0) {
            return null;
        }
        int lo = 0;
        int hi = quantProdutos - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = Integer.compare(produtosPorId[mid].hashCode(), id);
            if (cmp == 0) {
                return produtosPorId[mid];
            }
            if (cmp < 0) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return null;
    }

    static Produto buscarProdutoPorDescricao(String descricaoExata) {
        if (produtosPorDescricao == null || quantProdutos == 0) {
            return null;
        }
        int lo = 0;
        int hi = quantProdutos - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = produtosPorDescricao[mid].getDescricao().compareTo(descricaoExata);
            if (cmp == 0) {
                return produtosPorDescricao[mid];
            }
            if (cmp < 0) {
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return null;
    }

    static Produto localizarProduto() {
        cabecalho();
        System.out.println("Localizar produto (busca binária)");
        System.out.println("1 - Por identificador (código)");
        System.out.println("2 - Por descrição exata");
        Integer modo = lerNumero("Digite sua opção", Integer.class);
        if (modo == null) {
            return null;
        }
        if (modo == 1) {
            Integer numero = lerNumero("Digite o identificador do produto", Integer.class);
            if (numero == null) {
                return null;
            }
            return buscarProdutoPorId(numero);
        }
        if (modo == 2) {
            System.out.print("Digite a descrição exata do produto: ");
            String desc = teclado.nextLine().trim();
            return buscarProdutoPorDescricao(desc);
        }
        return null;
    }

    private static void mostrarProduto(Produto produto) {
        cabecalho();
        String mensagem = "Dados inválidos";
        
        if(produto!=null){
            mensagem = String.format("Dados do produto:\n%s", produto);            
        }
        
        System.out.println(mensagem);
    }

    private static void filtrarPorPrecoMaximo(){
        cabecalho();
        System.out.println("Filtrando por valor máximo:");
        double valor = lerNumero("valor", Double.class);
        StringBuilder relatorio = new StringBuilder();
        for (int i = 0; i < quantProdutos; i++) {
            if(produtos[i].valorDeVenda() < valor)
            relatorio.append(produtos[i]+"\n");
        }
        System.out.println(relatorio.toString());
    }

    static void ordenarProdutos(){
        cabecalho();
        if (produtos == null || quantProdutos == 0) {
            System.out.println("Não há produtos para ordenar.");
            return;
        }
        Integer opcaoOrd = exibirMenuOrdenadores();
        if (opcaoOrd == null || opcaoOrd == 0) {
            return;
        }
        Integer opcaoCmp = exibirMenuComparadores();
        if (opcaoCmp == null || opcaoCmp == 0) {
            return;
        }

        Comparator<Produto> comparador = (opcaoCmp == 2)
                ? new ComparadorPorCodigo()
                : new ComparadorPorDescricao();

        ordenador = switch (opcaoOrd) {
            case 1 -> new BubbleSort<>();
            case 2 -> new InsertionSort<>();
            case 3 -> new SelectionSort<>();
            case 4 -> new Mergesort<>();
            default -> null;
        };
        if (ordenador == null) {
            System.out.println("Opção de ordenador inválida.");
            return;
        }

        Produto[] amostra = Arrays.copyOf(produtos, quantProdutos);
        Produto[] ordenado = ordenador.ordenar(amostra, comparador);
        System.out.println("Comparações: " + ordenador.getComparacoes());
        System.out.println("Movimentações: " + ordenador.getMovimentacoes());
        System.out.println("Tempo de ordenação (ms): " + ordenador.getTempoOrdenacao());

        verificarSubstituicao(ordenado);
    }

    static void embaralharProdutos(){
        if (produtos == null || quantProdutos == 0) {
            return;
        }
        Collections.shuffle(Arrays.asList(produtos).subList(0, quantProdutos));
    }

    static void verificarSubstituicao(Produto[] copiaDados){
        cabecalho();
        System.out.print("Deseja sobrescrever os dados originais pelos ordenados (S/N)? ");
        String resposta = teclado.nextLine().toUpperCase();
        if (resposta.equals("S")) {
            produtos = Arrays.copyOf(copiaDados, copiaDados.length);
            quantProdutos = copiaDados.length;
            prepararIndicesOrdenados();
        }
    }

    static void listarProdutos(){
        cabecalho();
        for (int i = 0; i < quantProdutos; i++) {
            System.out.println(produtos[i]);
        }
    }

    public static void main(String[] args) {
        teclado = new Scanner(System.in);
        
        produtos = carregarProdutos(nomeArquivoDados);
        if (produtos != null && quantProdutos > 0) {
            prepararIndicesOrdenados();
        }
        embaralharProdutos();

        int opcao = -1;
        
        do {
            opcao = exibirMenuPrincipal();
            switch (opcao) {
                case 1 -> mostrarProduto(localizarProduto());
                case 2 -> filtrarPorPrecoMaximo();
                case 3 -> ordenarProdutos();
                case 4 -> embaralharProdutos();
                case 5 -> listarProdutos();
                case 0 -> System.out.println("FLW VLW OBG VLT SMP.");
            }
            pausa();
        }while (opcao != 0);
        teclado.close();
    }                        
}
