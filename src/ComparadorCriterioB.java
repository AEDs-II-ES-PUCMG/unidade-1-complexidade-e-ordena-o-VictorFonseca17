import java.util.Comparator;

/**
 * Critério B - Volume Total de Itens (crescente).
 * Desempate 1: Data do Pedido.
 * Desempate 2: Código Identificador do pedido.
 */
public class ComparadorCriterioB implements Comparator<Pedido> {

    @Override
    public int compare(Pedido o1, Pedido o2) {
        int c = Integer.compare(o1.getTotalItens(), o2.getTotalItens());
        if (c != 0) {
            return c;
        }
        c = o1.getDataPedido().compareTo(o2.getDataPedido());
        if (c != 0) {
            return c;
        }
        c = Integer.compare(o1.getIdPedido(), o2.getIdPedido());
        return c;
    }
}
