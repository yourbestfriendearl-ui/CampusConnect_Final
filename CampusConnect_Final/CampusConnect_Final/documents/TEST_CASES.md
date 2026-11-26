16 service tests executed and passed. 41 adapted TSA2 regression checks also passed. Evidence: evidence/service-tests.txt and evidence/compile.log. Fixtures and assertions are in src/test/java/campusconnect/test/ServiceTest.java. 13 JDBC cases are supplied but NOT executed: H2 download returned HTTP 403. No GUI acceptance or instructor defense is claimed. This is not an all-green acceptance report.

T01 | category estimates and priority boundaries
Expected: All four base estimates match TSA2; priority 5 subtracts one with a one-day floor; priority 0 is rejected.
Status: PASS - executed

T02 | duplicate ID leaves map queue set unchanged
Expected: Duplicate CC-001 throws DuplicateTicketException. Three records and the same pending IDs remain.
Status: PASS - executed

T03 | invalid PENDING to COMPLETED recovers
Expected: PENDING -> COMPLETED fails. CC-001 stays PENDING and indexes remain consistent.
Status: PASS - executed

T04 | empty queue returns Optional.empty
Expected: Empty service returns Optional.empty without throwing or changing state.
Status: PASS - executed

T05 | missing ticket and student searches
Expected: Unknown ticket and student produce empty search results.
Status: PASS - executed

T06 | priority estimate ID sorting ties
Expected: Priority/estimate ties produce CC-001, CC-003, CC-004, CC-002.
Status: PASS - executed

T07 | counts and average verified
Expected: Total 3, unique students 2, PENDING 3, DOCUMENT 1, average 5/3 days.
Status: PASS - executed

T08 | FIFO processes arrival not sorted priority
Expected: Second processed ticket is CC-002 despite CC-003 having higher priority.
Status: PASS - executed

T09 | deletion synchronizes queue and unique students
Expected: Removing CC-002 also removes its queue entry and last S0 membership in the set.
Status: PASS - executed

T10 | defensive list and entity copies
Expected: Changing a returned object cannot change stored priority; list mutation is rejected.
Status: PASS - executed

T11 | category status filter and student search
Expected: DOCUMENT/PENDING yields one record; S1 yields two.
Status: PASS - executed

T12 | terminal status cannot reopen
Expected: Completed ticket cannot return to PENDING.
Status: PASS - executed

T13 | restore preserves queue order and status
Expected: Restored service keeps the remaining pending order and valid statuses.
Status: PASS - executed

T14 | TSA2 compatibility no fixed batch limit
Expected: Capacity-one compatibility facade accepts two records and keeps the first priority tie.
Status: PASS - executed

T15 | exception wrapping retains original cause
Expected: Wrapped exception retains the same NumberFormatException cause.
Status: PASS - executed

T16 | missing remove and null status keep state
Expected: Missing deletion and null target status fail without removing any of three records.
Status: PASS - executed

D01 | schema initialization idempotent
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D02 | insert and reload
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D03 | prepared SQL preserves quote injection text
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D04 | duplicate rolls back
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D05 | invalid status transaction rollback
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D06 | FIFO persists arrival order
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D07 | delete and repeated delete recovery
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D08 | callback failure rolls back earlier changes
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D09 | SQL length failure rolls back deleted snapshot
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D10 | outage preserves cause and normal store recovers
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D11 | interrupted transaction cannot commit
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D12 | concurrent clients do not lose updates
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

D13 | separate JVM restart persistence
Expected: Run test-database.bat or sh test-database.sh with the real H2 driver. Assertions are included in DatabaseTest.java.
Status: BLOCKED - not run

M01 | Desktop workflow and confirmations
Expected: Run the README workflow; cancel deletion, verify no change; repeat with confirmation.
Status: PENDING - manual

M02 | EDT responsiveness / outage recovery
Expected: Run an operation, check progress and disabled controls. Test an unreachable database URL, then restore configuration and Refresh.
Status: PENDING - manual

M03 | Close and reopen with saved data
Expected: Verify records and queue order after terminating and relaunching the desktop app.
Status: PENDING - manual

M04 | Live defense and small change
Expected: Explain the layers; modify one rule and rerun relevant tests under instructor supervision.
Status: PENDING - instructor
