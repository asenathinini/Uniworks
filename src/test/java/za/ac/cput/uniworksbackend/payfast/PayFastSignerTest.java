package za.ac.cput.uniworksbackend.payfast;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PayFastSignerTest {

    private static Map<String, String> map(String... kv) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return m;
    }

    @Test
    void encodesLikePhpUrlencode() {
        assertEquals("a+b%2Ac%7Ed%2F%C3%A9", PayFastSigner.encode("a b*c~d/é"));
        assertEquals("a-b_c.d", PayFastSigner.encode("a-b_c.d"));
    }

    // expected values were computed independently from PayFast's documented algorithm
    @Test
    void requestSignatureSkipsEmptyFieldsAndKeepsOrder() {
        Map<String, String> f = map("merchant_id", "10000100", "merchant_key", "46f0cd694581a",
                "notify_url", "", "amount", "22.50", "item_name", "Uniworks Acceptance fee");
        assertEquals("merchant_id=10000100&merchant_key=46f0cd694581a&amount=22.50&item_name=Uniworks+Acceptance+fee",
                PayFastSigner.paramString(f, true));
        assertEquals("28cc6bba0896bacc86e6f0acb0daf145", PayFastSigner.signature(f, true, ""));
    }

    @Test
    void passphraseIsAppended() {
        Map<String, String> f = map("merchant_id", "10000100", "merchant_key", "46f0cd694581a",
                "amount", "22.50", "item_name", "Uniworks Acceptance fee");
        assertEquals("93d34a596be15ba14e71c9cd4a3f35ff", PayFastSigner.signature(f, true, "my pass*1"));
    }

    @Test
    void itnSignatureKeepsEmptyFields() {
        Map<String, String> f = map("m_payment_id", "UW-1", "custom_str1", "", "amount_gross", "22.50");
        assertEquals("2745c98ffd969a5e77288b37704bdc5f", PayFastSigner.signature(f, false, null));
        assertEquals("5ede2f039038a305296f23f02aebcf09", PayFastSigner.signature(f, true, null));
    }
}
