//
//  ContentView.swift
//  Equidate
//
//  Created by Mingchung Xia on 2025-08-13.
//

import SwiftUI
import Shared

struct ContentView: View {
    @SceneStorage("selectedTab") private var selectedTabIndex: Int = 0
    
    var body: some View {
        TabView(selection: $selectedTabIndex) {
            Tab("Home", systemImage: "house", value: 0) {
                NavigationView {
                    HomeView()
                }
            }
            
            Tab("Calendar", systemImage: "calendar", value: 1) {
                NavigationView {
                    CalendarView()
                }
            }
            
            Tab("Search", systemImage: "magnifyingglass", value: 2, role: .search) {
                NavigationView {
                    SearchView()
                }
            }
            
            Tab("Settings", systemImage: "gearshape", value: 3) {
                NavigationView {
                    SettingsView()
                }
            }
        }
    }
}

