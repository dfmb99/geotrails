import React, {FC, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../store/appStore";
import {connect} from "react-redux";
import {Log} from "../../../http/httpTypes";
import {getLogs} from "../../../http/http";
import './AllLogs.css'
import {Paper, Table, TableBody, TableCell, TableFooter, TableHead, TablePagination, TableRow} from "@material-ui/core";

interface IProps extends StateProps {
}

const AllLogs: FC<IProps> = (props) => {

    const [rows, setRows] = useState<Log[]>([])
    const [page, setPage] = useState<number>(0)
    const [nElements, setNElements] = useState<number>(10)
    const [total, setTotal] = useState<number>(0)

    const changePageSize = (event: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
        setNElements(parseInt(event.target.value, 10))
    }

    const changePage = (event: React.MouseEvent<HTMLButtonElement> | null, page: number) => {
        setPage(page)
    }

    useEffect(() => {
        console.log("token" + props.token)
        if (props.token !== '')
            getLogs(props.token, page, nElements, props.idiom.idiom).then(
                response => {
                    console.log(response)
                    setRows(response.data.content)
                    setTotal(response.data.total)
                }
            )
    }, [page, props.token, nElements])

    return (
        <Paper className='wrapper-all-logs'>
            <Table stickyHeader>
                <TableHead>
                    <TableRow className='table-head-cells-wrapper'>
                        <TableCell style={{width:'15%'}}>{props.idiom.allLogs.username}</TableCell>
                        <TableCell >{props.idiom.allLogs.ip}</TableCell>
                        {/* <TableCell>{props.idiom.allLogs.host}</TableCell>*/}
                        <TableCell>{props.idiom.allLogs.latlong}</TableCell>
                        <TableCell>{props.idiom.allLogs.city}</TableCell>
                        <TableCell>{props.idiom.allLogs.country}</TableCell>
                        <TableCell>{props.idiom.allLogs.instant}</TableCell>
                        <TableCell>Tipo</TableCell>
                    </TableRow>
                </TableHead>
                <TableBody>

                    {rows !== undefined ?
                     <>
                    {rows.map((row) => (
                        <TableRow className='general-table-cell-wrapper'>
                            <TableCell>{row.username}</TableCell>
                            <TableCell >{row.ip}</TableCell>
                            {/*  <TableCell>{row.host}</TableCell>*/}
                            <TableCell>{row.loginLatLon}</TableCell>
                            <TableCell>{row.city}</TableCell>
                            <TableCell>{row.country}</TableCell>
                            <TableCell>{row.loginInstant}</TableCell>
                            <TableCell>{row.type}</TableCell>
                        </TableRow>
                    ))}
                    </>
                    : null }
                </TableBody>
                <TableFooter>
                    <TableRow>
                        <TablePagination onChangePage={changePage} count={total}
                                         rowsPerPageOptions={[10, 20, 50]} rowsPerPage={nElements} page={page}
                                         labelRowsPerPage={props.idiom.allLogs.rowsPerPage}
                                         onChangeRowsPerPage={changePageSize} className='table-head-cells-wrapper'/>
                    </TableRow>
                </TableFooter>
            </Table>
        </Paper>
    )
}

export default connect(stateToProps)(AllLogs);
