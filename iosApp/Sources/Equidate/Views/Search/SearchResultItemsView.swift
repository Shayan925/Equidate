//
//  SearchResultItemsView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-11-10.
//

import SwiftUI
import Shared

struct SearchResultItemsView<LeadingActions: View, TrailingActions: View>: View {
    let stocks: [StockSearchResult]
    let onSelect: (StockSearchResult) -> Void

    let leadingActions: (StockSearchResult) -> LeadingActions
    let trailingActions: (StockSearchResult) -> TrailingActions

    init(
        stocks: [StockSearchResult],
        onSelect: @escaping (StockSearchResult) -> Void = { _ in },
        @ViewBuilder leadingActions: @escaping (StockSearchResult) -> LeadingActions = { _ in EmptyView() },
        @ViewBuilder trailingActions: @escaping (StockSearchResult) -> TrailingActions = { _ in EmptyView() }
    ) {
        self.stocks = stocks
        self.onSelect = onSelect
        self.leadingActions = leadingActions
        self.trailingActions = trailingActions
    }

    var body: some View {
        ForEach(stocks) { stock in
            Button(action: { onSelect(stock) }) {
                SearchItemView(stock: stock)
            }
            .buttonStyle(.plain)
            .swipeActions(edge: .leading) { leadingActions(stock) }
            .swipeActions(edge: .trailing) { trailingActions(stock) }
        }
    }
}
