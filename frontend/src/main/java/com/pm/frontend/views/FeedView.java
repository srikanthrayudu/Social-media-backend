package com.pm.frontend.views;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route(value = "feed", layout = MainLayout.class)
@PageTitle("Feed | Social App")
@PermitAll
public class FeedView extends VerticalLayout {

    public FeedView() {
        setSizeFull();
        setPadding(true);

        H2 title = new H2("Your Feed");
        Paragraph description = new Paragraph(
                "This is your social media feed. Posts and content will appear here."
        );

        add(title, description);
    }
}

