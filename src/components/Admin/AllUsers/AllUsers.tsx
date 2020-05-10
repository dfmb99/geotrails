import React, {FC, useEffect, useState} from 'react';
import {RegisterForm} from "../../../http/httpTypes";
import {getUsers} from "../../../http/http";
import {RouteComponentProps, withRouter} from "react-router";
import {dispatchToProps, stateToProps, StoreProps} from "../../../store/appStore";
import {TableBody} from "@material-ui/core";
import TableRow from "@material-ui/core/TableRow";
import TableCell from "@material-ui/core/TableCell";
import {connect} from "react-redux";

interface IProps extends  RouteComponentProps<any>, StoreProps {
}

const AllUsers : FC<IProps> = (props) => {

    const [rows, setRows] = useState<RegisterForm[]>([])
    const [total, setTotal] = useState<number>(0)
    const [nElements, setNElements] = useState<number>(10)
    const [page, setPage] = useState<number>(0)
    const [change, setChange] = useState<boolean>(false)

    useEffect(() => {
        if (props.token !== '')
            getUsers(props.token, page, nElements, props.idiom.idiom).then(
                response => {
                    setRows(response.data.content)
                    setTotal(response.data.total)
                }
            )
    }, [page, props.token, change, nElements])




    return (
    <div>
      AllUsers
        <TableBody>
            {rows.map((row, index) => (
                <TableRow className='general-users-table-cell-wrapper'>
                    <TableCell>{row.username}</TableCell>
                    <TableCell>{row.email}</TableCell>
                    <TableCell>{row.dateOfBirth}</TableCell>
                    <TableCell>{row.city}</TableCell>
                    <TableCell>{row.district}</TableCell>
                    <TableCell>{row.cellPhone}</TableCell>
                    <TableCell>{row.phone}</TableCell>
                    <TableCell>{row.address}</TableCell>
                </TableRow>
            ))}
             </TableBody>
    </div>
  );
}

export default connect(stateToProps, dispatchToProps)(withRouter(AllUsers))
