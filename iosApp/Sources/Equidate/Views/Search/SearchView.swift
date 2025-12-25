//
//  SearchView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-20.
//

import Foundation
import SwiftUI
import Shared

struct SearchView: View {
    @State private var viewModel: ViewModelBox<SearchViewModel>
    @FocusState private var isFocused: Bool

    @State private var watchlist: [Stock] = []
    @State private var searchResults: [StockSearchResult] = []
    @State private var selectedStockItem: Stock?
    @State private var query: String = ""

    // Debouncer
    @State private var pendingSearch: Task<Void, Never>? = nil

    init() {
        self._viewModel = .init(initialValue: .init { injectSearchViewModel() })
        self._watchlist = .init(initialValue: viewModel.ref.watchlist.value)
        self._searchResults = .init(initialValue: viewModel.ref.searchResults.value)
    }

    var body: some View {
        List {
            searchBar
            searchResultsSection
            watchlistSection
        }
        .scrollContentBackground(.hidden)
        .listStyle(.plain)
        .onAppear { viewModel.ref.onLaunch() }
        .onDisappear { pendingSearch?.cancel() }
        .collect(flow: viewModel.ref.watchlist, into: $watchlist)
        .collect(flow: viewModel.ref.searchResults, into: $searchResults)
        .animation(.bouncy, value: watchlist.count)
        .animation(.bouncy, value: searchResults.count)
        .sheet(item: $selectedStockItem) { stock in
            StockDetailsView({ injectStockDetailsViewModel(stock: stock) })
                .presentationDetents([.fraction(0.8), .large])
                .presentationDragIndicator(.visible)
        }
    }
}

private extension SearchView {
    var searchBar: some View {
        HStack {
            Image(systemName: "magnifyingglass")
                .foregroundStyle(.secondary)
            
            TextField("Search tickers...", text: $query)
                .focused($isFocused)
                .submitLabel(.done)
                .onSubmit {
                    let q = query.trimmingCharacters(in: .whitespacesAndNewlines)
                    guard !q.isEmpty else {
                        viewModel.ref.onAction(action: SearchViewModel.ActionClearSearch())
                        return
                    }
                    viewModel.ref.onAction(action: SearchViewModel.ActionSearch(query: q))
                }
                .onAppear {
                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
                        isFocused = true
                    }
                }
                .onChange(of: query) { _, newValue in
                    let trimmed = newValue.trimmingCharacters(in: .whitespacesAndNewlines)
                    if trimmed.isEmpty {
                        pendingSearch?.cancel()
                        viewModel.ref.onAction(action: SearchViewModel.ActionClearSearch())
                        return
                    }

                    pendingSearch?.cancel()
                    let snapshot = trimmed
                    pendingSearch = Task { @MainActor in
                        try? await Task.sleep(nanoseconds: 300_000_000)
                        guard snapshot == query.trimmingCharacters(in: .whitespacesAndNewlines) else { return }
                        viewModel.ref.onAction(action: SearchViewModel.ActionSearch(query: snapshot))
                    }
                }
            
            if isFocused {
                Button {
                    isFocused = false
                    query = ""
                    viewModel.ref.onAction(action: SearchViewModel.ActionClearSearch())
                } label: {
                    Image(systemName: "xmark.circle.fill")
                        .foregroundStyle(.secondary)
                        .imageScale(.medium)
                }
                .buttonStyle(.plain)
            }
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 10)
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(.ultraThinMaterial)
                .shadow(radius: 2)
        )
        .animation(.smooth, value: isFocused)
        .listSectionSeparator(.hidden)
    }

    var watchlistSection: some View {
        Section {
            StockItemsView(
                stocks: watchlist,
                onSelect: { selectedStockItem = $0 },
                trailingActions: { stock in
                    Button(role: .destructive, action: {
                        viewModel.ref.onAction(action: SearchViewModel.ActionRemoveFromWatchlist(stock: stock))
                    }) {
                        Image(systemName: "trash")
                    }
                }
            )
        } header: {
            Text("Watchlist")
                .font(.title3)
                .fontWeight(.semibold)
        }
    }
    
    var searchResultsSection: some View {
        Section {
            SearchResultItemsView(
                stocks: searchResults,
                trailingActions: { stock in
                    Button(action: {
                        isFocused = false
                        viewModel.ref.onAction(action: SearchViewModel.ActionAddToWatchlist(ticker: stock.ticker))
                    }) {
                        Image(systemName: "plus")
                    }
                    .tint(.green)
                }
            )
        } header: {
            Text("Search Results")
                .font(.title3)
                .fontWeight(.semibold)
        }
    }
}
