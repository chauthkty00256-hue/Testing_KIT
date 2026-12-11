package com.demo.testng;

import com.demo.model.Product;
import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import com.demo.servlet.ProductServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.ArgumentCaptor;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ProductServletTestNG {

    private ProductServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;
    private User adminUser;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new ProductServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        adminUser = new User(1, "admin", "Admin@123", "admin@minishop.vn", "ADMIN", true);

        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_TN_07 / TC_PROD_02: GET /products khi chua dang nhap bi chuyen huong ve /login")
    public void testDoGetUnauthenticatedRedirectsToLogin() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        servlet.doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verify(dispatcher, never()).forward(req, resp);
    }

    @SuppressWarnings("unchecked")
    @Test(groups = {"smoke", "regression"},
            description = "TC_TN_08 / TC_PROD_01: GET /products khi da dang nhap nap du 4 san pham mau")
    public void testDoGetAuthenticatedLoadsProducts() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(adminUser);
        when(req.getParameter("action")).thenReturn(null);
        when(req.getParameter("keyword")).thenReturn(null);

        servlet.doGet(req, resp);

        ArgumentCaptor<List<Product>> listCaptor = ArgumentCaptor.forClass(List.class);
        verify(req).setAttribute(eq("products"), listCaptor.capture());
        Assert.assertEquals(listCaptor.getValue().size(), 4, "Danh sach mac dinh phai co du 4 san pham mau");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"},
            description = "TC_TN_09 / TC_PROD_04-14: POST /products them moi va cap nhat (khi truyen dung id) thanh cong")
    public void testDoPostCreateAndUpdateProductSuccess() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(adminUser);

        // 1. Them moi (id rong)
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("sp008");
        when(req.getParameter("name")).thenReturn("Webcam Logitech C920");
        when(req.getParameter("price")).thenReturn("1650000");
        when(req.getParameter("quantity")).thenReturn("7");
        when(req.getParameter("category")).thenReturn("Phu kien");

        servlet.doPost(req, resp);
        verify(req).setAttribute("success", "Them san pham thanh cong!");
        Assert.assertTrue(DataStore.getInstance().findProductByCode("SP008").isPresent(),
                "San pham moi SP008 phai ton tai trong DataStore");

        // 2. Cap nhat (truyen dung tham so id=1)
        HttpServletRequest updateReq = mock(HttpServletRequest.class);
        when(updateReq.getContextPath()).thenReturn("");
        when(updateReq.getSession(false)).thenReturn(session);
        when(updateReq.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);
        when(updateReq.getParameter("id")).thenReturn("1");
        when(updateReq.getParameter("code")).thenReturn("SP001");
        when(updateReq.getParameter("name")).thenReturn("Keychron K2 Updated");
        when(updateReq.getParameter("price")).thenReturn("1950000");
        when(updateReq.getParameter("quantity")).thenReturn("12");
        when(updateReq.getParameter("category")).thenReturn("Phu kien");

        servlet.doPost(updateReq, resp);
        verify(updateReq).setAttribute("success", "Cap nhat san pham thanh cong!");
        Assert.assertEquals(DataStore.getInstance().findProductById(1).orElseThrow().getName(), "Keychron K2 Updated");
    }

    @Test(groups = {"regression"},
            description = "TC_TN_10 / TC_PROD_10-19: POST /products sai kieu so va GET delete ID ton tai/khong ton tai")
    public void testDoPostInvalidNumberAndDoGetDelete() throws Exception {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(adminUser);

        // 1. POST sai kieu so
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("SPERR");
        when(req.getParameter("name")).thenReturn("San pham loi gia");
        when(req.getParameter("price")).thenReturn("abc");
        when(req.getParameter("quantity")).thenReturn("5");
        when(req.getParameter("category")).thenReturn("Phu kien");

        servlet.doPost(req, resp);
        verify(req).setAttribute("error", "Gia hoac so luong phai la so hop le");

        // 2. GET delete ID=4 ton tai
        HttpServletRequest delOkReq = mock(HttpServletRequest.class);
        when(delOkReq.getSession(false)).thenReturn(session);
        when(delOkReq.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);
        when(delOkReq.getParameter("action")).thenReturn("delete");
        when(delOkReq.getParameter("id")).thenReturn("4");

        servlet.doGet(delOkReq, resp);
        verify(delOkReq).setAttribute("success", "Xoa san pham thanh cong!");
        Assert.assertTrue(DataStore.getInstance().findProductById(4).isEmpty(), "San pham ID=4 phai bi xoa");

        // 3. GET delete ID=999 khong ton tai
        HttpServletRequest delMissingReq = mock(HttpServletRequest.class);
        when(delMissingReq.getSession(false)).thenReturn(session);
        when(delMissingReq.getRequestDispatcher("/WEB-INF/views/products.jsp")).thenReturn(dispatcher);
        when(delMissingReq.getParameter("action")).thenReturn("delete");
        when(delMissingReq.getParameter("id")).thenReturn("999");

        servlet.doGet(delMissingReq, resp);
        verify(delMissingReq).setAttribute("error", "Khong tim thay san pham de xoa");
    }

    @Test(groups = {"regression"},
            description = "TC_TN_11 / TC_PROD_03 [R-02]: POST /products khi chua dang nhap phai bi chan va redirect /login")
    public void testDoPostUnauthenticatedMustRedirectToLogin() throws Exception {
        ProductService mockService = mock(ProductService.class);
        ProductServlet protectedServlet = new ProductServlet(mockService);

        when(req.getSession(false)).thenReturn(null);
        when(req.getParameter("id")).thenReturn("");
        when(req.getParameter("code")).thenReturn("SP999");
        when(req.getParameter("name")).thenReturn("San pham trai phep");
        when(req.getParameter("price")).thenReturn("100000");
        when(req.getParameter("quantity")).thenReturn("5");
        when(req.getParameter("category")).thenReturn("Phu kien");

        protectedServlet.doPost(req, resp);

        // Theo BR-PROD-01: Moi thao tac GET/POST tren /products yeu cau da dang nhap
        verify(resp, times(1)).sendRedirect("/login");
        verify(mockService, never()).create(any(), any(), anyDouble(), anyInt(), any());
    }
}
