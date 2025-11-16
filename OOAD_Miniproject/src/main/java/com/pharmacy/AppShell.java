package com.pharmacy;

import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.PWA;

@PWA(name = "Pharmacy Management System", shortName = "Pharmacy", offlineResources = { "images/logo.png" })
public class AppShell implements AppShellConfigurator {
}