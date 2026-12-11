package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class RegisterServletTestNG {

    private RegisterServlet servlet;
    private HttpServletRequest req;
    private HttpServletResponse resp;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DataStore.getInstance().reset();
        servlet = new RegisterServlet();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestDispatcher("/WEB-INF/views/register.jsp")).thenReturn(dispatcher);
    }

    @Test(groups = {"smoke", "regression"},
            description = "TC_TN_05 / TC_REG_01: Dang ky tai khoan hop le chuyen huong /login?registered=true")
    public void testRegisterValidRedirectsToLogin() throws Exception {
        when(req.getParameter("username")).thenReturn("tn_user01");
        when(req.getParameter("email")).thenReturn("tn01@fpt.vn");
        when(req.getParameter("password")).thenReturn("Pass@123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass@123");

        servlet.doPost(req, resp);

        verify(resp).sendRedirect("/login?registered=true");
        verify(dispatcher, never()).forward(req, resp);
        Assert.assertTrue(DataStore.getInstance().findUserByUsername("tn_user01").isPresent(),
                "User moi dang ky phai duoc luu vao DataStore");
    }

    @Test(groups = {"regression"},
            description = "TC_TN_06 / TC_REG_05: Dang ky trung username (ADMIN) bao loi va giu lai username/email")
    public void testRegisterDuplicateUsernameForwardsWithError() throws Exception {
        when(req.getParameter("username")).thenReturn("ADMIN");
        when(req.getParameter("email")).thenReturn("dup@fpt.vn");
        when(req.getParameter("password")).thenReturn("Pass@123");
        when(req.getParameter("confirmPassword")).thenReturn("Pass@123");

        servlet.doPost(req, resp);

        verify(req).setAttribute("error", "Username da ton tai");
        verify(req).setAttribute("username", "ADMIN");
        verify(req).setAttribute("email", "dup@fpt.vn");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }
}
