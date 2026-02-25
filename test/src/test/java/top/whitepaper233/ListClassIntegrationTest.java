package top.whitepaper233;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class ListClassIntegrationTest {
    @Test
    public void testListClass() {
        User user = new User();
        System.out.println(user);

        UserList list = new UserList();

        assertNotNull(list);
        assertTrue(list instanceof java.util.ArrayList);
        assertTrue(list instanceof java.util.List);

        // 测试构造函数
        UserList list2 = new UserList(list);
        assertEquals(0, list2.size());

        System.out.println(list.getClass().getGenericSuperclass());
        System.out.println(Arrays.toString(list.getClass().getGenericInterfaces()));
    }
}
