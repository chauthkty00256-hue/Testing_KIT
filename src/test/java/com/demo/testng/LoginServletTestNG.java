package com.demo.testng;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.ArgumentCaptor;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTestNG {

    private LoginServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new LoginServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_TN_01 / TC_AUTH_01: Dang nhap hop le luu currentUser vao session va redirect /products")
    public void testLoginValidRedirectsToProducts() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin@123");
        when(req.getSession(true)).thenReturn(session);

        servlet.doPost(req, resp);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(session).setAttribute(eq("currentUser"), userCaptor.capture());
        Assert.assertEquals(userCaptor.getValue().getUsername(), "admin", "Session currentUser phai la admin");
        verify(resp).sendRedirect("/products");
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_TN_02 / TC_AUTH_08: GET /login?registered=true gan thong bao thanh cong va forward login.jsp")
    public void testDoGetRegisteredTrueSetsSuccessMessage() throws Exception {
        when(req.getParameter("registered")).thenReturn("true");

        servlet.doGet(req, resp);

        verify(req).setAttribute("success", "Dang ky thanh cong! Vui long dang nhap.");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"},
            description = "TC_TN_03 / TC_AUTH_05: Dang nhap tai khoan khong ton tai forward lai login.jsp kem thong bao loi")
    public void testLoginNonExistentUserForwardsWithError() throws Exception {
        when(req.getParameter("username")).thenReturn("khongtontai");
        when(req.getParameter("password")).thenReturn("Pass@123");

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tai khoan khong ton tai");
        verify(req).setAttribute("username", "khongtontai");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"},
            description = "TC_TN_04 / TC_AUTH_06: Dang nhap tai khoan bi khoa (lockeduser) bao loi va khong tao session")
    public void testLoginLockedUserForwardsWithError() throws Exception {
        when(req.getParameter("username")).thenReturn("lockeduser");
        when(req.getParameter("password")).thenReturn("Lock@123");

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Tai khoan da bi khoa");
        verify(req).setAttribute("username", "lockeduser");
        verify(dispatcher).forward(req, resp);
        verify(req, never()).getSession(true);
        verify(resp, never()).sendRedirect(anyString());
    }
}
