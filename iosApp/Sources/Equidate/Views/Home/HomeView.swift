//
//  HomeView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-20.
//

import Foundation
import SwiftUI
import Shared

struct HomeView: View {
    @State private var viewModel: ViewModelBox<HomeViewModel>
    
    @State private var watchlist: [Stock] = []
    @State private var events: [Event] = []
    @State private var selectedStockItem: Stock?
    @State private var selectedEventItem: Event?
    
    private let currentDate: Date = .init()
    
    init() {
        self._viewModel = .init(initialValue: .init { injectHomeViewModel() } )
        self._watchlist = .init(initialValue: viewModel.ref.watchlist.value)
        self._events = .init(initialValue: viewModel.ref.events.value)
    }

    var body: some View {
        List {
            header
            watchlistSection
            upcomingEventsSection
        }
        .listStyle(.plain)
        .scrollContentBackground(.hidden)
        .onAppear { viewModel.ref.onLaunch() }
        .refreshable { viewModel.ref.onAction(action: HomeViewModel.ActionRefresh()) }
        .collect(flow: viewModel.ref.watchlist, into: $watchlist)
        .collect(flow: viewModel.ref.events, into: $events)
        .animation(.bouncy, value: watchlist.count)
        .animation(.bouncy, value: events.count)
        .sheet(item: $selectedStockItem) { stock in
            StockDetailsView({ injectStockDetailsViewModel(stock: stock) })
                .presentationDetents([.fraction(0.8), .large])
                .presentationDragIndicator(.visible)
        }
        .sheet(item: $selectedEventItem) { event in
            EventDetailsView({ injectEventDetailsViewModel(event: event) })
                .presentationDetents([.medium, .large])
                .presentationDragIndicator(.visible)
        }
    }
}

private extension HomeView {
    var header: some View {
        HStack {
            Text("Equidate")
                .font(.title)
                .fontWeight(.bold)
            Spacer()
            Text(currentDate, style: .date)
                .font(.body)
                .foregroundStyle(.gray)
        }
        .listRowSeparator(.hidden)
    }
    
    var watchlistSection: some View {
        Section {
            StockItemsView(
                stocks: watchlist,
                onSelect: { selectedStockItem = $0 },
                trailingActions: { stock in
                    Button(role: .destructive, action: {
                        viewModel.ref.onAction(action: HomeViewModel.ActionRemoveFromWatchlist(stock: stock))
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
    
    var upcomingEventsSection: some View {
        Section {
            EventItemsView(
                events: events,
                onSelect: { event in
                    selectedEventItem = event
                }
            )
        } header: {
            Text("Upcoming Events")
                .font(.title3)
                .fontWeight(.semibold)
        }
    }
}
