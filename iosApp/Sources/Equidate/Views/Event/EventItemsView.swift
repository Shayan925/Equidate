//
//  EventItemsView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-22.
//

import Foundation
import SwiftUI
import Shared

struct EventItemsView<LeadingActions: View, TrailingActions: View>: View {
    let events: [Event]
    let onSelect: (Event) -> Void

    @ViewBuilder var leadingActions: (Event) -> LeadingActions
    @ViewBuilder var trailingActions: (Event) -> TrailingActions

    init(
        events: [Event],
        onSelect: @escaping (Event) -> Void = { _ in },
        @ViewBuilder leadingActions: @escaping (Event) -> LeadingActions = { _ in EmptyView() },
        @ViewBuilder trailingActions: @escaping (Event) -> TrailingActions = { _ in EmptyView() }
    ) {
        self.events = events
        self.onSelect = onSelect
        self.leadingActions = leadingActions
        self.trailingActions = trailingActions
    }

    var body: some View {
        ForEach(events) { event in
            Button(action: { onSelect(event) }) {
                EventListItemView(event: event)
            }
            .id(event.id)
            .buttonStyle(.plain)
            .listRowSeparator(.hidden)
            .listRowBackground(Color.clear)
            .swipeActions(edge: .leading) { leadingActions(event) }
            .swipeActions(edge: .trailing) { trailingActions(event) }
        }
    }
}

