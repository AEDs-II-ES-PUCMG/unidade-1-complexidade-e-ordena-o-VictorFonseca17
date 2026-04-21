import java.util.Comparator;

/**
 * Critério A - Valor Final do Pedido (crescente).
 * Desempate 1: Volume Total de Itens (quantProdutos).
 * Desempate 2: Código Identificador do primeiro item do pedido.
 */
public class ComparadorCriterioA implements Comparator<Pedido> {

    @Override
    public int compare(Pedido o1, Pedido o2) {
        int c = Double.compare(o1.getTotalItens(), o2.getTotalItens());
        if (c !=0) {
            return c;
        }
        c = Double.compare(o1.getTotalItens(), o2.getTotalItens());
        if (c != 0) {
            return c;
        }
        c = Integer.compare(o1.getIdPedido(), o2.getIdPedido());
        return c;
    }
}
