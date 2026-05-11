CXX      = g++
CXXFLAGS = -std=c++11 -Wall

all: MulticastReceiver MulticastSender

MulticastReceiver: MulticastReceiver.cpp
	$(CXX) $(CXXFLAGS) -o $@ $<

MulticastSender: MulticastSender.cpp
	$(CXX) $(CXXFLAGS) -o $@ $<

clean:
	rm -f MulticastReceiver MulticastSender
