//
//  StockDetailsView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-20.
//

import Foundation
import SwiftUI
import Shared

struct StockDetailsView: View {
    @Environment(\.dismiss) private var dismiss
    
    @Bindable var viewModel: ViewModelBox<StockDetailsViewModel>
    
    @State private var events: [Event] = []
    @State private var isWatchlist: KotlinBoolean = false
    @State private var selectedEventItem: Event?
    @State private var isDescriptionExpanded: Bool = false
    @State private var showAddEvent: Bool = false
    
    private let currentDate: Date = .init()
    
    init(_ make: () -> StockDetailsViewModel) {
        self._viewModel = .init(wrappedValue: .init(make))
        self._events = .init(initialValue: viewModel.ref.events.value)
        self._isWatchlist = .init(initialValue: viewModel.ref.isWatchlist.value)
    }
    
    private var color: Color {
        switch viewModel.ref.stock.priceDirection {
        case .up: .green
        case .down: .red
        case .neutral: .gray
        }
    }
    
    var body: some View {
        NavigationStack {
            List {
                header
                stockSummarySection
                stockMetaSection
                stockDescription
                stockEvents
            }
            .listStyle(.plain)
            .scrollContentBackground(.hidden)
            .toolbar {
                ToolbarItem(placement: .topBarTrailing) {
                    toolbarMenu
                }
            }
            .collect(flow: viewModel.ref.isWatchlist, into: $isWatchlist)
            .collect(flow: viewModel.ref.events, into: $events)
            .animation(.bouncy, value: events.count)
            .animation(.bouncy, value: isDescriptionExpanded)
            .sheet(item: $selectedEventItem) { event in
                EventDetailsView({ injectEventDetailsViewModel(event: event) })
                    .presentationDetents([.medium, .large])
                    .presentationDragIndicator(.visible)
            }
            .sheet(isPresented: $showAddEvent) {
                AddEventView({ injectAddEventViewModel() }, date: currentDate, stock: viewModel.ref.stock)
                    .presentationDetents([.large])
                    .presentationDragIndicator(.visible)
            }
        }
    }
}

private extension StockDetailsView {
    var header: some View {
        Section {
            HStack(alignment: .lastTextBaseline) {
                StockLogo(stock: viewModel.ref.stock)
                    .frame(width: 40, height: 40)
                    .offset(y: 10)
                Text(viewModel.ref.stock.ticker)
                    .font(.title)
                    .fontWeight(.bold)
                Text(viewModel.ref.stock.labelName)
                    .font(.footnote)
                    .foregroundStyle(.gray)
                Spacer()
                Text(currentDate, style: .date)
                    .font(.footnote)
                    .foregroundStyle(.gray)
            }
            .listRowSeparator(.hidden, edges: [.top])
            .listRowBackground(Color.clear)
        }
    }
    
    var stockSummarySection: some View {
        Section {
            HStack(alignment: .center) {
                VStack(alignment: .leading, spacing: 4) {
                    Text(viewModel.ref.stock.labelPrice)
                        .font(.title2)
                        .fontWeight(.semibold)
                        .monospacedDigit()
                        .foregroundStyle(color)
                    
                    HStack(spacing: 8) {
                        Text(viewModel.ref.stock.labelChange)
                            .monospacedDigit()
                            .font(.subheadline)
                            .foregroundStyle(color)
                            .background(color.opacity(0.2))
                        
                        Text(viewModel.ref.stock.labelChangePercentage)
                            .monospacedDigit()
                            .font(.subheadline)
                            .foregroundStyle(color)
                            .background(color.opacity(0.2))
                    }
                }
                Spacer()
            }
            .listRowBackground(Color.clear)
        }
    }
    
    @ViewBuilder
    var stockMetaSection: some View {
        let stock = viewModel.ref.stock
        let metaItems = [
            stock.exchange,
            stock.sector,
            stock.country
        ].compactMap { $0 }.filter { !$0.isEmpty }
        
        if metaItems.isEmpty {
            EmptyView()
        } else {
            Section {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 8) {
                        ForEach(metaItems, id: \.self) { text in
                            BadgeItem(text: text, color: .gray)
                        }
                    }
                    .padding(.vertical, 4)
                }
                .listRowBackground(Color.clear)
                .listRowSeparator(.hidden)
            }
        }
    }
    
    var stockDescription: some View {
        Section {
            if !viewModel.ref.stock.labelDescription.isEmpty {
                VStack(alignment: .leading, spacing: 8) {
                    Text(viewModel.ref.stock.labelDescription)
                        .font(.callout)
                        .foregroundStyle(.secondary)
                        .lineLimit(isDescriptionExpanded ? nil : 6)
                        .fixedSize(horizontal: false, vertical: true)
                        .padding(.vertical, 4)

                    Button(action: { withAnimation(.spring) { isDescriptionExpanded.toggle() } }) {
                        Text(isDescriptionExpanded ? "Show less" : "Read more")
                            .font(.callout)
                            .fontWeight(.semibold)
                            .foregroundStyle(.tint)
                    }
                    .buttonStyle(.borderless)
                }
                .listRowBackground(Color.clear)
                .listRowSeparator(.hidden)
            }
        }
    }
    
    var stockEvents: some View {
        Section {
            EventItemsView(
                events: events,
                onSelect: { event in
                    selectedEventItem = event
                },
                trailingActions: { event in
                    Button(role: .destructive, action: { }) {
                        Image(systemName: "trash")
                    }
                }
            )
        }
    }
    
    var toolbarMenu: some View {
        Menu {
            if isWatchlist.boolValue {
                addEventButton
                removeButton
            } else {
                addWatchlistButton
            }
        } label: {
            Image(systemName: "ellipsis")
        }
    }
    
    var addWatchlistButton: some View {
        Button(action: {
            viewModel.ref.onAction(action: StockDetailsViewModel.ActionAddToWatchlist())
        }) {
            Label("Watchlist", systemImage: "plus.circle")
        }
    }
    
    var addEventButton: some View {
        Button(action: { showAddEvent.toggle() }) {
            Label("New Event", systemImage: "plus.circle")
        }
    }
    
    var removeButton: some View {
        Button(role: .destructive, action: {
            viewModel.ref.onAction(action: StockDetailsViewModel.ActionRemoveFromWatchlist())
            dismiss()
        }) {
            Label("Remove", systemImage: "trash")
        }
    }
}
