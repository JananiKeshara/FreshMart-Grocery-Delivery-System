package freshmart.decorator;

import java.util.List;

/**
 * DECORATOR PATTERN - the common interface of the plain bill and every
 * layer wrapped around it.
 */
public interface _2703095_BillComponent {

    
    double getAmount();

    
    List<_2703095_BillItem> getBreakdown();
}
