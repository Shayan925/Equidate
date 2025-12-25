//
//  CalendarView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-09-20.
//

import Foundation
import SwiftUI
import Shared

struct CalendarView: View {
    @State private var viewModel: ViewModelBox<CalendarViewModel>

    @State private var events: [Event] = []
    @State private var selectedDate: Date = .now
    @State private var showAddSheet: Bool = false
    @State private var selectedEventItem: Event?
    
    init() {
        self._viewModel = .init(initialValue: .init { injectCalendarViewModel() })
        self._events = .init(initialValue: viewModel.ref.events.value)
    }
    
    var body: some View {
        List {
            datePickerSection
            eventsSection
        }
        .listStyle(.plain)
        .scrollContentBackground(.hidden)
        .onAppear { viewModel.ref.onAction(action: CalendarViewModel.ActionSelectDate(date: selectedDate.toKotlinLocalDate())) }
        .collect(flow: viewModel.ref.events, into: $events)
        .animation(.bouncy, value: events.count)
        .sheet(item: $selectedEventItem) { event in
            EventDetailsView({ injectEventDetailsViewModel(event: event) })
                .presentationDetents([.medium, .large])
                .presentationDragIndicator(.visible)
        }
        .sheet(isPresented: $showAddSheet) {
            AddEventView({ injectAddEventViewModel() }, date: selectedDate)
                .presentationDetents([.large])
                .presentationDragIndicator(.visible)
        }
    }
}

private extension CalendarView {
    var datePickerSection: some View {
        Section {
            DatePicker(
                "Date",
                selection: $selectedDate,
                displayedComponents: [.date]
            )
            .datePickerStyle(.graphical)
            .labelsHidden()
            .listRowSeparator(.hidden)
            .listRowBackground(Color.clear)
            .onChange(of: selectedDate) { _, newValue in
                viewModel.ref.onAction(
                    action: CalendarViewModel.ActionSelectDate(
                        date: newValue.toKotlinLocalDate()
                    )
                )
            }
        }
    }
    
    var eventsSection: some View {
        Section {
            if events.isEmpty {
                emptyState(date: selectedDate)
                    .listRowSeparator(.hidden)
                    .listRowBackground(Color.clear)
            } else {
                EventItemsView(
                    events: events,
                    onSelect: { event in
                        selectedEventItem = event
                    }
                )
            }
        } header: {
            HStack {
                selectedDateLabel
                Spacer()
                addEventButton
            }
        }
    }
    
    var selectedDateLabel: some View {
        Text(selectedDate, style: .date)
            .font(.title3)
            .fontWeight(.semibold)
    }
    
    var addEventButton: some View {
        Button(action: { showAddSheet.toggle() }) {
            Image(systemName: "plus.circle.fill")
                .imageScale(.large)
        }
        .buttonStyle(.plain)
    }
    
    @ViewBuilder
    func emptyState(date: Date) -> some View {
        HStack {
            Image(systemName: "calendar.badge.exclamationmark")
                .imageScale(.large)
            VStack(alignment: .leading) {
                Text("No events")
                    .font(.headline)
                Text(date, style: .date)
                    .font(.subheadline)
                    .foregroundStyle(.secondary)
            }
            Spacer()
        }
        .padding()
        .background(
            RoundedRectangle(cornerRadius: 16, style: .continuous)
                .fill(.ultraThinMaterial)
        )
    }
}
