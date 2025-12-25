//
//  StockItemsView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-22.
//

import Foundation
import SwiftUI
import Shared

struct StockItemsView<LeadingActions: View, TrailingActions: View>: View {
    let stocks: [Stock]
    let onSelect: (Stock) -> Void

    @ViewBuilder var leadingActions: (Stock) -> LeadingActions
    @ViewBuilder var trailingActions: (Stock) -> TrailingActions

    init(
        stocks: [Stock],
        onSelect: @escaping (Stock) -> Void = { _ in },
        @ViewBuilder leadingActions: @escaping (Stock) -> LeadingActions = { _ in EmptyView() },
        @ViewBuilder trailingActions: @escaping (Stock) -> TrailingActions = { _ in EmptyView() }
    ) {
        self.stocks = stocks
        self.onSelect = onSelect
        self.leadingActions = leadingActions
        self.trailingActions = trailingActions
    }

    var body: some View {
        ForEach(stocks) { stock in
            Button(action: { onSelect(stock) }) {
                StockListItemView(stock: stock)
            }
            .id(stock.id)
            .buttonStyle(.plain)
            .swipeActions(edge: .leading) { leadingActions(stock) }
            .swipeActions(edge: .trailing) { trailingActions(stock) }
        }
    }
}

